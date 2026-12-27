from pathlib import Path
import numpy as np
from PIL import Image, ImageFilter

IMAGE_EXTS = {".png", ".jpg", ".jpeg", ".webp", ".bmp"}

PALETTE = np.array(
    [
        [195, 35, 255],   # electric violet
        [255, 25, 175],   # hot magenta
        [120, 20, 215],   # deep bruised purple
        [255, 140, 240],  # bright glitch core
        [235, 35, 95],    # crimson-violet fringe
    ],
    dtype=np.float32,
)


def _resize_mask(mask: np.ndarray, size: tuple[int, int], nearest: bool = False) -> np.ndarray:
    h, w = size[1], size[0]
    resample = Image.Resampling.NEAREST if nearest else Image.Resampling.BILINEAR
    arr = np.clip(mask * 255.0, 0, 255).astype(np.uint8)
    return np.asarray(Image.fromarray(arr, mode="L").resize((w, h), resample=resample), dtype=np.float32) / 255.0


def add_violet_corruption_noise(
    input_path: Path,
    output_path: Path,
    intensity: float = 0.45,
    seed: int | None = 42,
    pixel_art_mode: bool = True,
    affect_transparent: bool = False,
) -> None:
    """
    Applies readable, Starsector-style violet/magenta glitch corruption while
    preserving the underlying subject silhouette.
    """
    rng = np.random.default_rng(seed)

    img = Image.open(input_path).convert("RGBA")
    orig_size = img.size
    alpha = np.asarray(img.getchannel("A"), dtype=np.float32)
    orig_rgb = np.asarray(img.convert("RGB"), dtype=np.float32)
    h, w, _ = orig_rgb.shape

    k = float(np.clip(intensity, 0.0, 3.0))
    if k == 0.0:
        img.save(output_path)
        return

    cell = max(2, min(h, w) // 48) if pixel_art_mode else 1
    gh, gw = max(1, h // cell), max(1, w // cell)

    # 1. Subtle scanline shifts (capped so shapes don't shear apart)
    torn = orig_rgb.copy()
    num_bands = int(max(2, (h / 18.0) * k))
    max_shift = max(2, min(w // 12, int(w * 0.08 * k)))
    for _ in range(num_bands):
        y = int(rng.integers(0, h))
        band_h = int(rng.integers(1, max(2, h // 28 + 1)))
        shift = int(rng.integers(-max_shift, max_shift + 1))
        y2 = min(h, y + band_h)
        torn[y:y2] = np.roll(torn[y:y2], shift, axis=1)

    # Anchor back to original so tearing reads as a glitch, not a scrambled image
    out = orig_rgb * (1.0 - min(0.65, 0.55 * k)) + torn * min(0.65, 0.55 * k)

    # 2. Restrained chromatic fringe (no green-channel nuke)
    r_shift = int(rng.integers(-max(1, w // 64), max(2, w // 64 + 1)))
    b_shift = int(rng.integers(1, max(2, w // 36 + 1)))
    fringe = out.copy()
    fringe[:, :, 0] = np.roll(out[:, :, 0], r_shift, axis=1)
    fringe[:, :, 2] = np.roll(out[:, :, 2], b_shift, axis=1)
    fringe_mix = min(0.45, 0.35 * k)
    out = out * (1.0 - fringe_mix) + fringe * fringe_mix

    # 3. Targeted violet/magenta noise (stays mostly on highlights/edges)
    lum = orig_rgb.mean(axis=2) / 255.0
    coarse_grid = rng.random((gh, gw)).astype(np.float32)
    coarse_mask = _resize_mask(coarse_grid, (w, h), nearest=pixel_art_mode)
    fine_mask = rng.random((h, w)).astype(np.float32)

    corrupt_mask = (0.55 * coarse_mask + 0.45 * fine_mask) * (0.25 + 0.95 * lum)
    threshold = np.clip(0.82 - 0.32 * k, 0.36, 0.85)
    active = corrupt_mask > threshold

    palette_grid = PALETTE[rng.integers(0, len(PALETTE), size=(gh, gw))]
    chosen = np.stack(
        [
            _resize_mask(palette_grid[:, :, c] / 255.0, (w, h), nearest=pixel_art_mode) * 255.0
            for c in range(3)
        ],
        axis=2,
    )

    blend = np.clip((corrupt_mask - threshold) * 2.2 * k, 0.0, 0.72)
    out[active] = out[active] * (1.0 - blend[active, None]) + chosen[active] * blend[active, None]

    # 4. Small, sparse glitch rectangles (scaled gently)
    area_scale = np.clip((h * w) / (128.0 * 128.0), 0.5, 3.0)
    num_blocks = int(4 * k * area_scale)
    for _ in range(num_blocks):
        bw = int(rng.integers(max(3, w // 24), max(5, w // 8 + 1)))
        bh = int(rng.integers(1, max(2, h // 28 + 1)))
        x0 = int(rng.integers(0, max(1, w - bw)))
        y0 = int(rng.integers(0, max(1, h - bh)))
        patch = out[y0 : y0 + bh, x0 : x0 + bw]
        if rng.random() < 0.55:
            # Dark purple bruise instead of blacking out the block
            tint = np.array([55, 12, 95], dtype=np.float32)
            out[y0 : y0 + bh, x0 : x0 + bw] = patch * 0.55 + tint * 0.45
        else:
            tint = PALETTE[int(rng.integers(0, len(PALETTE)))]
            out[y0 : y0 + bh, x0 : x0 + bw] = np.clip(patch * 0.5 + tint * 0.6, 0, 255)

    # 5. Thin tendrils (kept as accents, not a web)
    tendril_mask = np.zeros((h, w), dtype=np.float32)
    num_tendrils = int(5 * k * min(area_scale, 2.0))
    for _ in range(num_tendrils):
        x = int(rng.integers(0, w))
        y = int(rng.integers(0, h))
        steps = int(rng.integers(max(4, min(h, w) // 10), max(8, min(h, w) // 3)))
        for _ in range(steps):
            if 0 <= y < h and 0 <= x < w:
                tendril_mask[y, x] = 1.0
            x = int(np.clip(x + rng.integers(-2, 3), 0, w - 1))
            y = int(np.clip(y + rng.integers(-1, 2), 0, h - 1))

    t_active = tendril_mask > 0.5
    out[t_active] = np.clip(out[t_active] * 0.45 + np.array([225, 65, 255], dtype=np.float32) * 0.65, 0, 255)

    # 6. Light violet bloom (preserves contrast)
    glow_radius = 0.6 if pixel_art_mode else 1.8
    glow = np.asarray(
        Image.fromarray(np.clip(out, 0, 255).astype(np.uint8)).filter(
            ImageFilter.GaussianBlur(radius=glow_radius)
        ),
        dtype=np.float32,
    )
    glow[:, :, 1] *= 0.6
    bloom_mix = min(0.28, 0.22 * k)
    out = np.clip(out * (1.0 - bloom_mix * 0.5) + glow * bloom_mix, 0, 255)

    # 7. Alpha handling (no hole-punching by default)
    if affect_transparent:
        final_alpha = np.maximum(alpha, tendril_mask * 160.0)
    else:
        sprite_mask = alpha > 10.0
        final_alpha = alpha
        out = np.where(sprite_mask[..., None], out, orig_rgb)

    rgba = np.dstack([out.astype(np.uint8), np.clip(final_alpha, 0, 255).astype(np.uint8)])
    result = Image.fromarray(rgba, mode="RGBA")
    if result.size != orig_size:
        result = result.resize(orig_size, resample=Image.Resampling.NEAREST)
    result.save(output_path)


def convert_folder(
    input_dir: Path | None = None,
    intensity: float = 0.45,
    base_seed: int = 42,
    suffix: str = "_corrupted",
    pixel_art_mode: bool = True,
    affect_transparent: bool = False,
) -> None:
    script_dir = Path(__file__).resolve().parent
    src_dir = input_dir or script_dir
    out_dir = script_dir / "corrupted"
    out_dir.mkdir(exist_ok=True)

    files = sorted(
        p
        for p in src_dir.iterdir()
        if p.is_file()
        and p.suffix.lower() in IMAGE_EXTS
        and not p.stem.endswith(suffix)
    )

    if not files:
        print(f"No matching images found in {src_dir} (extensions: {sorted(IMAGE_EXTS)})")
        return

    for i, src in enumerate(files):
        dst = out_dir / f"{src.stem}{suffix}.png"
        add_violet_corruption_noise(
            input_path=src,
            output_path=dst,
            intensity=intensity,
            seed=base_seed + i,
            pixel_art_mode=pixel_art_mode,
            affect_transparent=affect_transparent,
        )
        print(f"Converted: {src.name} -> {dst.relative_to(script_dir)}")


# ============================================================================
# Set your corruption strength here (0.0 = none, 0.45 = light, 1.0 = strong, 2.0+ = heavy)
# ============================================================================
INTENSITY = 1.25
PIXEL_ART_MODE = True
AFFECT_TRANSPARENT = False
BASE_SEED = 42


if __name__ == "__main__":
    convert_folder(
        intensity=INTENSITY,
        base_seed=BASE_SEED,
        pixel_art_mode=PIXEL_ART_MODE,
        affect_transparent=AFFECT_TRANSPARENT,
    )
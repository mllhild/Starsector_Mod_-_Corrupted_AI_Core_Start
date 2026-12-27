from pathlib import Path
import numpy as np
from PIL import Image, ImageFilter

IMAGE_EXTS = {".png", ".jpg", ".jpeg", ".webp", ".bmp"}

PALETTE = np.array(
    [
        [195, 35, 255],   # electric violet
        [255, 25, 175],   # hot magenta
        [110, 10, 220],   # deep bruised purple
        [255, 145, 245],  # blown-out glitch core
        [240, 20, 95],    # crimson-violet fringe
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
    intensity: float = 075,
    seed: int | None = 42,
    pixel_art_mode: bool = True,
    affect_transparent: bool = False,
) -> None:
    """
    Applies heavy Starsector-style violet/magenta glitch corruption noise to an image.
    """
    rng = np.random.default_rng(seed)

    img = Image.open(input_path).convert("RGBA")
    orig_size = img.size
    alpha = np.asarray(img.getchannel("A"), dtype=np.float32)
    rgb = np.asarray(img.convert("RGB"), dtype=np.float32)
    h, w, _ = rgb.shape

    k = float(np.clip(intensity, 0.0, 2.0))
    if k == 0.0:
        img.save(output_path)
        return

    # Optional coarse working grid for crisp pixel-art corruption
    cell = max(1, min(h, w) // 48) if pixel_art_mode else 1
    gh, gw = max(1, h // cell), max(1, w // cell)

    # 1. Hard horizontal scanline tearing (keep the torn image as the base)
    out = rgb.copy()
    num_bands = int(max(6, (h / 5.0) * k))
    for _ in range(num_bands):
        y = int(rng.integers(0, h))
        band_h = int(rng.integers(1, max(2, h // 12 + 1)))
        shift = int(rng.integers(-max(4, w // 4), max(5, w // 4 + 1)))
        y2 = min(h, y + band_h)
        out[y:y2] = np.roll(out[y:y2], shift, axis=1)

    # 2. Aggressive chromatic aberration + violet channel bias
    r_shift = int(rng.integers(-max(2, w // 32), max(3, w // 32 + 1)))
    b_shift = int(rng.integers(max(2, w // 24), max(4, w // 8 + 1)))
    fringe = out.copy()
    fringe[:, :, 0] = np.roll(out[:, :, 0], r_shift, axis=1)
    fringe[:, :, 2] = np.roll(out[:, :, 2], b_shift, axis=1)
    # Swap/crush green to push midtones into magenta/violet
    fringe[:, :, 1] = np.minimum(fringe[:, :, 1], np.maximum(fringe[:, :, 0], fringe[:, :, 2]) * 0.35)
    out = out * (1.0 - min(0.85, 0.55 * k)) + fringe * min(0.85, 0.55 * k)

    # 3. Multi-scale violet/magenta noise mask (lower threshold, stronger coverage)
    lum = out.mean(axis=2) / 255.0
    coarse_grid = rng.random((gh, gw)).astype(np.float32)
    coarse_mask = _resize_mask(coarse_grid, (w, h), nearest=pixel_art_mode)
    fine_mask = rng.random((h, w)).astype(np.float32)

    corrupt_mask = (0.65 * coarse_mask + 0.35 * fine_mask) * (0.55 + 0.75 * lum)
    threshold = max(0.18, 0.62 - 0.34 * k)
    active = corrupt_mask > threshold

    palette_grid = PALETTE[rng.integers(0, len(PALETTE), size=(gh, gw))]
    chosen = np.stack(
        [
            _resize_mask(palette_grid[:, :, c] / 255.0, (w, h), nearest=pixel_art_mode) * 255.0
            for c in range(3)
        ],
        axis=2,
    )

    blend = np.clip((corrupt_mask - threshold) * 3.2 * k, 0.0, 0.96)
    out[active] = out[active] * (1.0 - blend[active, None]) + chosen[active] * blend[active, None]

    # 4. Blocky corruption rectangles (scaled to image area)
    area_scale = max(1.0, (h * w) / (128.0 * 128.0))
    num_blocks = int(14 * k * min(area_scale, 6.0))
    block_type = np.zeros((h, w), dtype=np.int8)  # 0 = none, 1 = void, 2 = neon, 3 = invert
    for _ in range(num_blocks):
        bw = int(rng.integers(max(3, w // 16), max(6, w // 3 + 1)))
        bh = int(rng.integers(max(1, h // 40), max(3, h // 10 + 1)))
        x0 = int(rng.integers(0, max(1, w - bw)))
        y0 = int(rng.integers(0, max(1, h - bh)))
        mode_roll = rng.random()
        code = 1 if mode_roll < 0.45 else (2 if mode_roll < 0.85 else 3)
        block_type[y0 : y0 + bh, x0 : x0 + bw] = code

    void_mask = block_type == 1
    neon_mask = block_type == 2
    inv_mask = block_type == 3

    out[void_mask] = out[void_mask] * 0.12 + np.array([38, 0, 68], dtype=np.float32) * 0.88
    out[neon_mask] = np.clip(out[neon_mask] * 0.25 + chosen[neon_mask] * 0.95, 0, 255)
    out[inv_mask] = np.clip((255.0 - out[inv_mask]) * np.array([1.05, 0.45, 1.25], dtype=np.float32), 0, 255)

    # 5. Random-walk tendrils (thicker & more numerous)
    tendril_mask = np.zeros((h, w), dtype=np.float32)
    num_tendrils = int(18 * k * min(area_scale, 4.0))
    for _ in range(num_tendrils):
        x = int(rng.integers(0, w))
        y = int(rng.integers(0, h))
        steps = int(rng.integers(max(8, min(h, w) // 5), max(16, (h + w) // 2)))
        for _ in range(steps):
            if 0 <= y < h and 0 <= x < w:
                r = 1 if (pixel_art_mode and k > 0.8) else 0
                tendril_mask[max(0, y - r) : min(h, y + r + 1), max(0, x - r) : min(w, x + r + 1)] = 1.0
            x = int(np.clip(x + rng.integers(-3, 4), 0, w - 1))
            y = int(np.clip(y + rng.integers(-2, 3), 0, h - 1))

    t_active = tendril_mask > 0.5
    out[t_active] = np.clip(out[t_active] * 0.15 + np.array([235, 55, 255], dtype=np.float32), 0, 255)

    # 6. Halation / violet bloom
    glow_radius = 1.0 if pixel_art_mode else 3.2
    glow = np.asarray(
        Image.fromarray(np.clip(out, 0, 255).astype(np.uint8)).filter(
            ImageFilter.GaussianBlur(radius=glow_radius)
        ),
        dtype=np.float32,
    )
    glow[:, :, 1] *= 0.45  # keep bloom magenta-tinted
    out = np.clip(out * 0.72 + glow * 0.52, 0, 255)

    # 7. Alpha handling
    if affect_transparent:
        final_alpha = np.maximum(alpha, (tendril_mask * 240.0 + (block_type > 0) * 160.0))
    else:
        sprite_mask = alpha > 10.0
        # Eroded/eaten holes inside opaque sprites for genuine corruption
        holes = sprite_mask & (coarse_mask < 0.12 * min(k, 1.2)) & (rng.random((h, w)) < 0.35 * k)
        final_alpha = np.where(holes, alpha * 0.15, alpha)
        out = np.where(sprite_mask[..., None], out, rgb)

    rgba = np.dstack([out.astype(np.uint8), np.clip(final_alpha, 0, 255).astype(np.uint8)])
    result = Image.fromarray(rgba, mode="RGBA")
    if result.size != orig_size:
        result = result.resize(orig_size, resample=Image.Resampling.NEAREST)
    result.save(output_path)

def convert_folder(
    input_dir: Path | None = None,
    intensity: float = 0.75,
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


if __name__ == "__main__":
    convert_folder()
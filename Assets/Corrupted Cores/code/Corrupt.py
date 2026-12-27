from pathlib import Path
import numpy as np
from PIL import Image, ImageFilter

IMAGE_EXTS = {".png", ".jpg", ".jpeg", ".webp", ".bmp"}


def add_violet_corruption_noise(
    input_path: Path,
    output_path: Path,
    intensity: float = 0.75,
    seed: int | None = 42,
    pixel_art_mode: bool = True,
) -> None:
    """
    Applies Starsector-style violet/magenta glitch corruption noise to an image.
    """
    rng = np.random.default_rng(seed)

    img = Image.open(input_path).convert("RGBA")
    orig_size = img.size
    alpha = np.array(img.getchannel("A"), dtype=np.float32)

    rgb = np.array(img.convert("RGB"), dtype=np.float32)
    h, w, _ = rgb.shape

    intensity = float(np.clip(intensity, 0.0, 1.5))

    # 1. Horizontal scanline shifts
    torn = rgb.copy()
    num_bands = int(max(3, (h / 10) * intensity))
    for _ in range(num_bands):
        y = int(rng.integers(0, h))
        band_h = int(rng.integers(1, max(2, h // 18 + 1)))
        shift = int(rng.integers(-max(2, w // 10), max(3, w // 10 + 1)))
        y2 = min(h, y + band_h)
        torn[y:y2] = np.roll(torn[y:y2], shift, axis=1)

    # 2. Chromatic fringe
    r_shift = int(rng.integers(-2, 3))
    b_shift = int(rng.integers(1, max(2, w // 24 + 2)))
    fringe = torn.copy()
    fringe[:, :, 0] = np.roll(torn[:, :, 0], r_shift, axis=1)
    fringe[:, :, 2] = np.roll(torn[:, :, 2], b_shift, axis=1)
    rgb = rgb * 0.55 + fringe * 0.45

    # 3. Multi-scale violet/magenta noise mask
    lum = rgb.mean(axis=2) / 255.0
    base_noise = rng.random((h, w)).astype(np.float32)

    gh = max(4, h // 6)
    gw = max(4, w // 6)
    coarse = rng.random((gh, gw)).astype(np.float32)
    coarse_mask = (
        np.array(
            Image.fromarray((coarse * 255).astype(np.uint8), mode="L").resize(
                (w, h), resample=Image.Resampling.BILINEAR
            ),
            dtype=np.float32,
        )
        / 255.0
    )

    corrupt_mask = (0.55 * coarse_mask + 0.45 * base_noise) * (0.35 + 0.95 * lum)
    threshold = max(0.32, 0.78 - 0.32 * intensity)
    active = corrupt_mask > threshold

    palette = np.array(
        [
            [185, 45, 255],   # electric violet
            [255, 40, 175],   # hot magenta
            [120, 20, 210],   # deep bruised purple
            [255, 130, 235],  # bright glitch core
            [235, 35, 85],    # crimson-violet fringe
        ],
        dtype=np.float32,
    )
    chosen = palette[rng.integers(0, len(palette), size=(h, w))]

    # 4. Blocky glitch rectangles
    num_blocks = int(8 * intensity)
    block_mask = np.zeros((h, w), dtype=bool)
    for _ in range(num_blocks):
        bw = int(rng.integers(max(2, w // 18), max(4, w // 6 + 1)))
        bh = int(rng.integers(1, max(2, h // 22 + 1)))
        x0 = int(rng.integers(0, max(1, w - bw)))
        y0 = int(rng.integers(0, max(1, h - bh)))
        block_mask[y0 : y0 + bh, x0 : x0 + bw] = rng.random() < 0.75

    # 5. Random-walk tendrils
    tendril_mask = np.zeros((h, w), dtype=np.float32)
    num_tendrils = int(10 * intensity)
    for _ in range(num_tendrils):
        x = int(rng.integers(0, w))
        y = int(rng.integers(0, h))
        steps = int(rng.integers(max(4, min(h, w) // 8), max(8, min(h, w) // 2)))
        for _ in range(steps):
            if 0 <= y < h and 0 <= x < w:
                tendril_mask[y, x] = 1.0
            x += int(rng.integers(-2, 3))
            y += int(rng.integers(-1, 2))

    # Blend corruption layers
    blend_strength = np.clip((corrupt_mask - threshold) * 2.4 * intensity, 0.0, 0.92)
    out = rgb.copy()
    out[active] = (
        out[active] * (1.0 - blend_strength[active, None])
        + chosen[active] * blend_strength[active, None]
    )

    dark_blocks = block_mask & (rng.random((h, w)) < 0.65)
    out[dark_blocks] = (
        out[dark_blocks] * 0.25 + np.array([45, 5, 70], dtype=np.float32) * 0.75
    )
    bright_blocks = block_mask & (~dark_blocks)
    out[bright_blocks] = np.clip(
        out[bright_blocks] * 0.4 + chosen[bright_blocks] * 0.85, 0, 255
    )

    t_active = tendril_mask > 0.5
    out[t_active] = np.clip(
        out[t_active] * 0.2 + np.array([230, 70, 255], dtype=np.float32) * 0.9, 0, 255
    )

    glow = Image.fromarray(np.clip(out, 0, 255).astype(np.uint8)).filter(
        ImageFilter.GaussianBlur(radius=0.8 if pixel_art_mode else 2.0)
    )
    out = np.clip(out * 0.82 + np.array(glow, dtype=np.float32) * 0.28, 0, 255)

    final_alpha = np.maximum(alpha, tendril_mask * 220.0)
    rgba = np.dstack(
        [out.astype(np.uint8), np.clip(final_alpha, 0, 255).astype(np.uint8)]
    )

    result = Image.fromarray(rgba, mode="RGBA")
    if result.size != orig_size:
        result = result.resize(orig_size, resample=Image.Resampling.NEAREST)
    result.save(output_path)


def convert_folder(
    intensity: float = 0.75,
    base_seed: int = 42,
    suffix: str = "_corrupted",
    pixel_art_mode: bool = True,
) -> None:
    script_dir = Path(__file__).resolve().parent
    out_dir = script_dir / "corrupted"
    out_dir.mkdir(exist_ok=True)

    files = sorted(
        p for p in script_dir.iterdir()
        if p.is_file() and p.suffix.lower() in IMAGE_EXTS and not p.stem.endswith(suffix)
    )

    for i, src in enumerate(files):
        dst = out_dir / f"{src.stem}{suffix}.png"
        add_violet_corruption_noise(
            input_path=src,
            output_path=dst,
            intensity=intensity,
            seed=base_seed + i,
            pixel_art_mode=pixel_art_mode,
        )
        print(f"Converted: {src.name} -> {dst.relative_to(script_dir)}")


if __name__ == "__main__":
    convert_folder()
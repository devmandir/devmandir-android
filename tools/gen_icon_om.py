"""Ami's Om logo (16 Dec) -> launcher icon layers, splash icon and the in-app splash image.

Run: python3 -I tools/gen_icon_om.py <cleaned logo png> <repo root>
The logo PNG is Ami's "Glossy Golden Om Emblem" with stray specks removed and cropped to its outline.
- res/drawable-nodpi/ic_launcher_foreground.webp 432 px = 108 dp layer, logo 66 dp wide (fills the 66 dp safe zone)
- res/drawable-nodpi/ic_launcher_monochrome.png  same, white silhouette for Android 13 themed icons
- res/drawable-nodpi/splash_icon.webp            960 px = 240 dp, logo 146 dp wide (inside the 160 dp circle)
- assets/ui/logo_om.webp                         the logo alone, 600 px wide, for the in-app splash
"""
import sys, os
from PIL import Image

logo = Image.open(sys.argv[1]).convert("RGBA")
root = sys.argv[2]
res = os.path.join(root, "app/src/main/res/drawable-nodpi")
os.makedirs(res, exist_ok=True)

def place(W, layer_dp, width_dp):
    s = W / layer_dp
    lw = round(width_dp * s); lh = round(lw * logo.height / logo.width)
    L = logo.resize((lw, lh), Image.LANCZOS)
    out = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    out.paste(L, ((W - lw) // 2, (W - lh) // 2), L)
    return out

fg = place(432, 108, 66)
fg.save(os.path.join(res, "ic_launcher_foreground.webp"), "WEBP", quality=90, method=6)
mono = Image.new("RGBA", fg.size, (255, 255, 255, 0)); mono.putalpha(fg.split()[3])
mono.save(os.path.join(res, "ic_launcher_monochrome.png"), optimize=True)
place(960, 240, 146).save(os.path.join(res, "splash_icon.webp"), "WEBP", quality=90, method=6)
w = 600; small = logo.resize((w, round(w * logo.height / logo.width)), Image.LANCZOS)
small.save(os.path.join(root, "app/src/main/assets/ui/logo_om.webp"), "WEBP", quality=88, method=6)
for f in ("ic_launcher_foreground.webp", "ic_launcher_monochrome.png", "splash_icon.webp"):
    print(f, os.path.getsize(os.path.join(res, f)))
print("logo_om.webp", os.path.getsize(os.path.join(root, "app/src/main/assets/ui/logo_om.webp")), small.size)

"""Genera los banners del README (portada-en.png y portada-es.png) con Edge sin ventana.

Uso: python docs/portada/gen.py
"""
import subprocess
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
EDGE = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"

TEXTS = {
    "en": (
        "Rules you can't drop<br>on impulse",
        [
            ("AI image detection", "Two models on your phone. Images never leave it"),
            ("Email approval", "Your partner signs off before you loosen a rule"),
            ("App blocking", "Apps, websites, Shorts and Reels"),
            ("Adult content filter", "On-screen text, websites and DNS"),
            ("Strict mode", "Locks your profiles and risky settings"),
            ("Uninstall protection", "Android won't let you remove the app"),
            ("Schedules and limits", "By time, opens, Wi-Fi or location"),
            ("Panic button", "Blocks your phone, with no undo"),
        ],
        "Free and open source · No ads · Email, DNS and full adult lists need your server · Image detection: Android 11+",
    ),
    "es": (
        "Reglas que no quitas<br>por impulso",
        [
            ("Detección de imágenes", "Dos modelos en tu teléfono. Las imágenes no salen"),
            ("Aprobación por correo", "Tu compañero autoriza antes de aflojar una regla"),
            ("Bloqueo de apps", "Apps, webs, Shorts y Reels"),
            ("Filtro adulto", "Texto en pantalla, webs y DNS"),
            ("Modo estricto", "Protege tus perfiles y los ajustes delicados"),
            ("Contra desinstalación", "Android no deja quitar la app"),
            ("Horarios y límites", "Por tiempo, aperturas, wifi o ubicación"),
            ("Botón de pánico", "Bloquea el teléfono y no se deshace"),
        ],
        "Gratis y libre · Sin anuncios · Correo, DNS y listas adultas requieren tu servidor · Imágenes: Android 11+",
    ),
}

PAGE = """<!doctype html><meta charset="utf-8"><style>
* {{ margin:0; padding:0; box-sizing:border-box }}
body {{ width:1600px; height:900px; overflow:hidden; font-family:'Segoe UI',sans-serif; color:#E9FBF8;
  background:radial-gradient(1000px 800px at 80% 40%, #0F6F6A 0%, transparent 70%), linear-gradient(135deg,#072E33,#041C20) }}
.left {{ position:absolute; left:64px; top:62px; width:780px }}
h2 {{ font-size:60px; line-height:1.1; letter-spacing:-1px }}
.grid {{ display:grid; grid-template-columns:1fr 1fr; gap:16px; margin-top:34px }}
.card {{ height:132px; padding:18px 20px; border-radius:18px; background:rgba(233,251,248,.07); border:1px solid #1F6660 }}
.card b {{ display:flex; align-items:center; gap:12px; font-size:26px; white-space:nowrap }}
.card b i {{ width:12px; height:12px; border-radius:50%; background:#FFB020; flex:none }}
.card span {{ display:block; margin-top:8px; font-size:20px; line-height:1.35; color:#A9D9D3 }}
.foot {{ margin-top:28px; white-space:nowrap; font-size:17px; color:#7FB5AF }}
.phone {{ position:absolute; width:280px; height:606px; padding:10px; border-radius:44px; background:#0B1516;
  border:2px solid #3B5A5C; box-shadow:0 34px 70px rgba(0,0,0,.55) }}
.phone img {{ width:100%; height:100%; object-fit:cover; object-position:top; border-radius:33px; display:block }}
</style>
<div class="left"><h2>{title}</h2><div class="grid">{cards}</div><div class="foot">{foot}</div></div>
<div class="phone" style="left:872px;top:182px;transform:rotate(-5deg)"><img src="{inicio}"></div>
<div class="phone" style="left:1290px;top:182px;transform:rotate(5deg)"><img src="{proteccion}"></div>
<div class="phone" style="left:1081px;top:132px;z-index:2"><img src="{bloqueo}"></div>
"""

for lang, (title, cards, foot) in TEXTS.items():
    shots = {n: (HERE.parent / "capturas" / lang / f"{n}.png").as_uri() for n in ("inicio", "bloqueo", "proteccion")}
    html = PAGE.format(
        title=title,
        cards="".join(f'<div class="card"><b><i></i>{a}</b><span>{b}</span></div>' for a, b in cards),
        foot=foot,
        **shots,
    )
    with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as tmp:
        page = Path(tmp) / "portada.html"
        page.write_text(html, encoding="utf-8")
        out = HERE / f"portada-{lang}.png"
        subprocess.run(
            [EDGE, "--headless", "--disable-gpu", "--hide-scrollbars", f"--user-data-dir={tmp}/perfil",
             "--allow-file-access-from-files", "--window-size=1600,900", f"--screenshot={out}", page.as_uri()],
            check=True, capture_output=True, timeout=60,
        )
        print(out.name, out.stat().st_size)

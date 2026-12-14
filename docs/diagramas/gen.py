# Genera los JSON de Archify en es y en desde un solo diseño.
import json
def t(es,en): return es if L=="es" else en
for L in ("es","en"):
    n=lambda i,ty,l,s,x,y:{"id":i,"type":ty,"label":l,"sublabel":s,"pos":[x,y],"size":[160,68]}
    e=lambda i,a,b,l,**k:dict(id=i,**{"from":a},to=b,label=l,**k)
    d={"schema_version":1,"diagram_type":"architecture",
     "meta":{"title":t("Arquitectura de FocusGuard","FocusGuard architecture"),"quality_profile":"showcase","viewBox":[1220,660]},
     "components":[
      n("imagenes","security",t("Modelos de imagen","Image models"),"GantMan + NudeNet",40,100),
      n("a11y","frontend",t("Accesibilidad","Accessibility"),t("app, URL y texto","app, URL and text"),40,260),
      n("decision","backend",t("App FocusGuard","FocusGuard app"),"core-decision + Room",280,260),
      n("bloqueo","frontend",t("Pantalla de bloqueo","Lock screen"),t("superposición","overlay"),280,400),
      n("vpn","security",t("VPN DNS local","Local DNS VPN"),t("filtro adulto","adult filter"),40,520),
      n("caddy","cloud","Caddy","HTTPS",560,260),
      n("api","backend",t("API FocusGuard","FocusGuard API"),"Node + Fastify",800,260),
      n("pg","database","PostgreSQL",t("cuentas y solicitudes","accounts, requests"),800,400),
      n("adguard","security","AdGuard Home",t("DNS sobre HTTPS","DNS over HTTPS"),560,520),
      n("fcm","external","Firebase FCM",t("opcional","optional"),560,100),
      n("socio","external",t("Compañero","Partner"),t("aprueba cambios","approves changes"),1040,260)],
     "boundaries":[
      {"kind":"region","label":t("Teléfono Android","Android phone"),"wraps":["imagenes","a11y","decision","bloqueo","vpn"]},
      {"kind":"region","label":"VPS (Docker Compose)","wraps":["caddy","api","pg","adguard"]}],
     "connections":[
      e("img","imagenes","a11y",t("puntúa","scores"),fromSide="bottom",toSide="top",labelDy=50),
      e("ev","a11y","decision",t("eventos","events")),
      e("lock","decision","bloqueo",t("bloquear","block"),variant="emphasis",fromSide="bottom",toSide="top",labelDy=50),
      e("https","decision","caddy","HTTPS",variant="emphasis"),
      e("proxy","caddy","api",""),
      e("sql","api","pg","SQL",fromSide="bottom",toSide="top",labelDy=50),
      e("doh","vpn","adguard",t("DoH (vía Caddy)","DoH (via Caddy)"),variant="security"),
      e("push","api","fcm","push",variant="dashed",fromSide="top",toSide="right"),
      e("push2","fcm","decision",t("respuesta lista","answer ready"),variant="dashed",fromSide="left",toSide="top"),
      e("mail","api","socio",t("correo","email"),variant="security"),
      e("resp","socio","api",t("aprueba / rechaza (web)","approve / reject (web)"),variant="dashed",fromSide="bottom",toSide="bottom")],
     "cards":[
      {"dot":"emerald","title":t("Privacidad","Privacy"),"items":[t("Texto e imágenes no salen del teléfono","Screen text and images never leave the phone")]},
      {"dot":"rose","title":t("Aprobaciones","Approvals"),"items":[t("Debilitar la protección pide el sí del compañero","Weakening protection needs the partner's yes")]},
      {"dot":"cyan","title":"DNS","items":[t("AdGuard Home descarga sus reglas de la API","AdGuard Home pulls its rules from the API")]}]}
    if L=="en": d["meta"]["locale"]="en"
    d["connections"]=[{k:v for k,v in c.items() if v!=""} for c in d["connections"]]
    json.dump(d,open(f"docs/diagramas/arquitectura.{L}.json","w",encoding="utf-8"),ensure_ascii=False,indent=1)

#!/usr/bin/env python3
"""Dibuja los paisajes de «Fondo de inicio» (SVG) en la carpeta indicada. Luego se pasan a res/drawable-nodpi/bg_*.webp a 1920x1080.
Uso: python3 tools/fondos.py CARPETA"""
import math
import random
import sys

W, H = 960, 540


def grad(i, stops, x2=0, y2=1):
    s = ''.join(f'<stop offset="{o}" stop-color="{c}"/>' for o, c in stops)
    return f'<linearGradient id="{i}" x1="0" y1="0" x2="{x2}" y2="{y2}">{s}</linearGradient>'


def sky(stops):
    return f'<defs>{grad("sky", stops)}</defs><rect width="{W}" height="{H}" fill="url(#sky)"/>'


def glow(x, y, r, c, op=.8):
    i = f'gl{x}{y}{r}'
    return (f'<defs><radialGradient id="{i}"><stop offset="0" stop-color="{c}" stop-opacity="{op}"/>'
            f'<stop offset="1" stop-color="{c}" stop-opacity="0"/></radialGradient></defs>'
            f'<circle cx="{x}" cy="{y}" r="{r}" fill="url(#{i})"/>')


def line(y, a, seed, f=1.0):
    """Perfil suave: suma de ondas."""
    r = random.Random(seed)
    w = [(r.uniform(.6, 1.4) * f * (k + 1), r.uniform(0, 6.28), 1 / (k + 1.2)) for k in range(4)]
    return lambda x: y - a * (.5 + .5 * sum(p * math.sin(q * x / W * 6.28 + s) for q, s, p in w) / 1.6)


def hill(fn, c, c2=None, i=None):
    d = ''.join(f'L{x},{fn(x):.1f}' for x in range(0, W + 8, 8))
    fill, defs = c, ''
    if c2:
        fill, defs = f'url(#{i})', f'<defs>{grad(i, [(0, c), (1, c2)])}</defs>'
    return f'{defs}<path d="M0,{H}{d}L{W},{H}Z" fill="{fill}"/>'


def ridge(y, a, seed, step=(120, 210), rough=2):
    """Sierra: lista de puntos con cumbres y vertientes quebradas."""
    r = random.Random(seed)
    p, x = [(-60, y)], -60
    while x < W + 60:
        w = r.randint(*step)
        t = y - r.uniform(.45, 1) * a
        p += [(x + w * r.uniform(.42, .58), t), (x + w, y - r.uniform(0, .25) * a)]
        x += w
    for _ in range(rough):
        q = [p[0]]
        for (x1, y1), (x2, y2) in zip(p, p[1:]):
            m = r.uniform(.4, .6)
            q += [(x1 + (x2 - x1) * m, y1 + (y2 - y1) * m + r.uniform(-.07, .07) * abs(x2 - x1)), (x2, y2)]
        p = q
    return p


def poly(p, c, base=H):
    return f'<path d="M{p[0][0]:.1f},{base}' + ''.join(f'L{x:.1f},{y:.1f}' for x, y in p) + f'L{p[-1][0]:.1f},{base}Z" fill="{c}"/>'


def peaks(y, a, seed, light, dark, snow=None, step=(200, 330)):
    """Montañas con cara iluminada y cara en sombra, y nieve en la cumbre."""
    r = random.Random(seed)
    o, x, tops = '', -120, []
    while x < W + 60:
        w = r.randint(*step)
        tops.append((x + w * r.uniform(.42, .58), y - r.uniform(.5, 1) * a, x - w * .22, x + w * 1.22))
        x += w * .8
    for tx, ty, l, rr in sorted(tops, key=lambda t: t[1], reverse=True):
        h = y + 60 - ty
        mid = [(tx, ty), (tx + h * .06, ty + h * .2), (tx - h * .05, ty + h * .42), (tx + h * .09, ty + h * .7), (tx, y + 60)]
        m = ' '.join(f'{a_:.1f},{b_:.1f}' for a_, b_ in mid)
        o += f'<polygon points="{l:.1f},{y+60} {tx:.1f},{ty:.1f} {rr:.1f},{y+60}" fill="{light}"/><polygon points="{l:.1f},{y+60} {m}" fill="{dark}"/>'
        if snow:
            k = .34
            lx, rx, sy = tx + (l - tx) * k, tx + (rr - tx) * k, ty + h * k
            z = [(tx, ty), (rx, sy), (tx + (rx - tx) * .68, sy - h * .07), (tx + (rx - tx) * .42, sy + h * .06), (tx + (rx - tx) * .16, sy - h * .04),
                 (tx + (lx - tx) * .2, sy + h * .07), (tx + (lx - tx) * .5, sy - h * .06), (tx + (lx - tx) * .74, sy + h * .03), (lx, sy)]
            o += f'<polygon points="{" ".join(f"{a_:.1f},{b_:.1f}" for a_, b_ in z)}" fill="{snow}"/>'
            z2 = [(tx, ty)] + [q for q in mid[1:2]] + [(tx, sy - h * .02)] + z[5:]
            o += f'<polygon points="{" ".join(f"{a_:.1f},{b_:.1f}" for a_, b_ in z2)}" fill="{dark}" opacity=".28"/>'
    return o + f'<rect y="{y+59}" width="{W}" height="{H-y-59}" fill="{light}"/>'


def pine(x, y, h, c):
    o = f'<rect x="{x-h*.03:.1f}" y="{y-h*.14:.1f}" width="{h*.06:.1f}" height="{h*.16:.1f}" fill="{c}"/>'
    for a, b, w in ((0, .42, .15), (.2, .66, .21), (.42, .9, .27)):
        o += f'<polygon points="{x:.1f},{y-h*(1-a):.1f} {x+h*w:.1f},{y-h*(1-b):.1f} {x-h*w:.1f},{y-h*(1-b):.1f}" fill="{c}"/>'
    return o


def pines(fn, c, seed, n, h, x0=0, x1=W):
    r = random.Random(seed)
    return ''.join(pine(x, fn(x) + 5, r.uniform(*h), c) for x in sorted(r.uniform(x0, x1) for _ in range(n)))


def stars(seed, n, ymax):
    r = random.Random(seed)
    return ''.join(f'<circle cx="{r.uniform(0,W):.0f}" cy="{r.uniform(0,1)**1.3*ymax:.0f}" r="{r.choice((.6,.7,.9,1.3)):.1f}" fill="#fff" opacity="{r.uniform(.35,.95):.2f}"/>' for _ in range(n))


def cloud(x, y, s, c, op):
    return f'<g opacity="{op}" fill="{c}"><rect x="{x-70*s}" y="{y}" width="{150*s}" height="{13*s}" rx="{6.5*s}"/><rect x="{x-34*s}" y="{y-10*s}" width="{88*s}" height="{14*s}" rx="{7*s}"/><rect x="{x+20*s}" y="{y+10*s}" width="{100*s}" height="{10*s}" rx="{5*s}"/></g>'


def sparkle(x, y0, y1, c, seed, n=46, sp=80):
    r = random.Random(seed)
    o = ''
    for k in range(n):
        t = k / n
        y, w = y0 + (y1 - y0) * t, r.uniform(16, 70) * (.5 + t)
        o += f'<rect x="{x-w/2+r.uniform(-1,1)*(10+sp*t):.1f}" y="{y:.1f}" width="{w:.1f}" height="{1.4+t*1.4:.1f}" rx="1" fill="{c}" opacity="{.8-.6*t:.2f}"/>'
    return o


def bird(x, y, s, c):
    return f'<path d="M{x-9*s},{y-3*s} Q{x-4*s},{y-7*s} {x},{y} Q{x+4*s},{y-7*s} {x+9*s},{y-3*s}" fill="none" stroke="{c}" stroke-width="{1.5*s}" stroke-linecap="round"/>'


def haze(y, h, c, op):
    """Bruma: de nada a «op» hacia abajo."""
    i = f'hz{y}'
    return (f'<defs><linearGradient id="{i}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{c}" stop-opacity="0"/>'
            f'<stop offset="1" stop-color="{c}" stop-opacity="{op}"/></linearGradient></defs><rect y="{y}" width="{W}" height="{h}" fill="url(#{i})"/>')


def mar():
    return (sky([(0, '#1f2f70'), (.28, '#7b4a8e'), (.46, '#ff8264'), (.6, '#ffd08a')]) + glow(690, 268, 260, '#ffdf9a')
            + cloud(500, 120, 1.1, '#ff9d86', .5) + cloud(830, 88, 1.3, '#ffb08f', .45) + cloud(300, 190, .9, '#ff9d86', .35)
            + '<circle cx="690" cy="268" r="44" fill="#fff3cf"/>'
            + hill(line(324, 36, 21, .8), '#8d4f82') + hill(line(324, 22, 5, 1.3), '#6b3f78')
            + f'<defs>{grad("sea", [(0, "#d9707a"), (.25, "#7d4686"), (1, "#2b2560")])}</defs><rect y="318" width="{W}" height="222" fill="url(#sea)"/>'
            + sparkle(690, 322, 470, '#ffe6b4', 4) + bird(560, 170, 1, '#3b2a5e') + bird(590, 158, .8, '#3b2a5e') + bird(610, 178, .7, '#3b2a5e')
            + '<g transform="translate(850,342)"><path d="M-26,0 L26,0 L18,11 L-18,11Z" fill="#2b2056"/><path d="M-1,-52 L-1,-3 L-26,-3Z" fill="#ffe9cf"/><path d="M3,-44 L3,-3 L20,-3Z" fill="#ffc9a8"/></g>'
            + hill(line(500, 26, 9, .6), '#1d1a48'))


def sierra():
    o = sky([(0, '#4a4f9c'), (.3, '#c67aa0'), (.5, '#ffb38c'), (.68, '#ffe0b0')]) + glow(660, 250, 300, '#fff0c0', .9) + '<circle cx="660" cy="250" r="30" fill="#fff8e0"/>'
    for y, a, s, c in ((330, 130, 3, '#d991a4'), (360, 120, 14, '#b9749a'), (395, 105, 25, '#8d5a8d'), (435, 95, 36, '#5f4279')):
        o += poly(ridge(y, a, s), c) + haze(y - 90, H - y + 90, '#ffd9b8', .22)
    f = line(480, 40, 8)
    return o + hill(f, '#35295a') + pines(f, '#35295a', 5, 60, (22, 52)) + bird(520, 150, 1.1, '#5a3a72') + bird(552, 138, .8, '#5a3a72')


def noche():
    o = sky([(0, '#070b2a'), (.35, '#1b2160'), (.6, '#4b3b8c'), (.75, '#8a5aa6')]) + stars(7, 190, 330)
    o += glow(735, 128, 150, '#dfe3ff', .5) + '<circle cx="735" cy="128" r="36" fill="#f4f1ff"/><circle cx="724" cy="120" r="6" fill="#d9d6f2"/><circle cx="744" cy="138" r="8" fill="#d9d6f2"/><circle cx="746" cy="114" r="4" fill="#d9d6f2"/>'
    o += '<path d="M420,70 L520,104" stroke="#fff" stroke-width="1.6" stroke-linecap="round" opacity=".7"/>'
    o += poly(ridge(350, 120, 44), '#3c3578') + poly(ridge(390, 100, 9), '#2a2760')
    f = line(440, 44, 12)
    return o + hill(f, '#181842') + pines(f, '#181842', 3, 70, (30, 78)) + hill(line(505, 24, 2), '#0e0f2d')


def nieve():
    o = sky([(0, '#3f6fb5'), (.35, '#8fbbe2'), (.6, '#f3dfe4')]) + glow(800, 150, 260, '#fff6e0', .8) + cloud(420, 110, 1.2, '#fff', .55) + cloud(860, 80, 1, '#fff', .5)
    o += peaks(340, 210, 13, '#9db8d8', '#6d8bb5', '#ffffff') + haze(230, 200, '#e8f0f9', .6)
    f, g = line(410, 40, 4), line(465, 36, 15)
    return (o + hill(f, '#e6eff9', '#c3d5ea', 'n1') + pines(f, '#3f6478', 6, 34, (30, 62)) + hill(g, '#f8fbff', '#cfdef0', 'n2')
            + pines(g, '#27475c', 2, 15, (54, 96), 440, 950))


def campo():
    o = sky([(0, '#3f8fcf'), (.35, '#9ed3ec'), (.62, '#fff0c6')]) + glow(780, 130, 220, '#fff7d0', .9) + '<circle cx="780" cy="130" r="32" fill="#fffbe6"/>'
    o += cloud(470, 100, 1.3, '#fff', .8) + cloud(690, 190, .8, '#fff', .6) + cloud(250, 170, 1, '#fff', .5)
    o += hill(line(335, 50, 31), '#9cc8a4') + hill(line(365, 50, 6), '#79b57c')
    f = line(400, 52, 17)
    o += hill(f, '#f2cd5c', '#d9a23e', 'c1')
    for k in range(9):   # surcos
        o += f'<path d="M{560+k*46},400 Q{540+k*52},450 {470+k*78},540" fill="none" stroke="#c98f35" stroke-width="1.6" opacity=".45"/>'
    r = random.Random(3)
    g = line(455, 42, 23)
    o += hill(g, '#5a9a54', '#2f6d42', 'c2')
    for _ in range(13):
        x, s = r.uniform(380, 950), r.uniform(9, 17)
        y = g(x)
        o += f'<rect x="{x-1.2:.1f}" y="{y-s*.9:.1f}" width="2.6" height="{s:.1f}" fill="#4a3b2c"/><ellipse cx="{x:.1f}" cy="{y-s*1.35:.1f}" rx="{s*.85:.1f}" ry="{s*.72:.1f}" fill="#2f6b3d"/><ellipse cx="{x+s*.2:.1f}" cy="{y-s*1.55:.1f}" rx="{s*.5:.1f}" ry="{s*.4:.1f}" fill="#4b8d4d"/>'
    o += '<g transform="translate(652,352)"><path d="M-16,40 L-12,-6 L12,-6 L16,40Z" fill="#fffaf0"/><path d="M2,40 L2,-6 L12,-6 L16,40Z" fill="#e2d6c4"/><path d="M-14,-6 L0,-24 L14,-6Z" fill="#a8533e"/><rect x="-4" y="22" width="8" height="18" rx="4" fill="#6b4a36"/>'
    for a in (28, 118, 208, 298):
        o += f'<g transform="rotate({a} 0 -10)"><rect x="-1" y="-48" width="2" height="38" fill="#5c4433"/><rect x="1" y="-47" width="8" height="28" fill="#fff" opacity=".9"/></g>'
    return o + '</g>' + hill(line(515, 22, 8), '#205236')


def lago():
    o = sky([(0, '#1f4a7d'), (.3, '#5fa6c0'), (.52, '#fbd9a6')]) + glow(700, 230, 240, '#fff2cc', .85) + cloud(420, 110, 1.1, '#fff', .45) + cloud(840, 130, .9, '#fff', .4)
    m = peaks(262, 160, 27, '#5f86a0', '#3f6480', '#f2f7fa', (210, 330))
    f = line(322, 26, 5)
    b = hill(f, '#2f5b58') + pines(f, '#24494a', 9, 62, (18, 40))
    o += f'<g id="up">{m}{b}</g><defs><clipPath id="w"><rect y="326" width="{W}" height="214"/></clipPath>{grad("lk", [(0, "#8fc0c4"), (1, "#1d4d6b")])}</defs>'
    o += f'<rect y="326" width="{W}" height="214" fill="url(#lk)"/><g clip-path="url(#w)" opacity=".42"><g transform="translate(0,652) scale(1,-1)">{m.replace("url(#", "url(#")}{b}</g></g>'
    r = random.Random(1)
    for k in range(34):
        y = 334 + k * 5.4
        w = r.uniform(40, 190)
        o += f'<rect x="{r.uniform(300, 920)-w/2:.0f}" y="{y:.0f}" width="{w:.0f}" height="1.5" rx="1" fill="#fff" opacity="{r.uniform(.08,.3):.2f}"/>'
    g = line(520, 26, 3)
    o += '<g transform="translate(770,398)"><path d="M-40,0 Q0,16 40,0 L30,12 Q0,20 -30,12Z" fill="#7a3b2c"/><path d="M-40,0 Q0,16 40,0 L36,-1 Q0,12 -36,-1Z" fill="#c9694a"/><path d="M-6,4 L26,-22" stroke="#e9c9a0" stroke-width="2.4" stroke-linecap="round"/></g>'
    return o + hill(g, '#143236') + pines(g, '#143236', 4, 7, (110, 190), 850, 960)


def desierto():
    o = sky([(0, '#5b3a86'), (.3, '#d9657f'), (.52, '#ffae6e'), (.66, '#ffe0a0')]) + glow(620, 240, 280, '#fff0b8', .9) + '<circle cx="620" cy="240" r="52" fill="#fff4cf"/>'
    o += cloud(840, 110, 1.2, '#ffb59a', .5) + poly([(700, 330), (712, 268), (770, 262), (786, 300), (830, 304), (846, 250), (900, 246), (918, 330)], '#a34d63', 340)

    def dune(y, a, s, l, d, i):
        f = line(y, a, s, .7)
        # cresta en sombra: la misma curva, desplazada
        g = lambda x: f(x) + 10 + 46 * (.5 + .5 * math.sin(x / 110 + s))
        up = ''.join(f'L{x},{f(x):.1f}' for x in range(0, W + 8, 8))
        dn = ''.join(f'L{x},{g(x):.1f}' for x in range(W, -8, -8))
        return hill(f, l, d, i) + f'<path d="M0,{f(0):.1f}{up}{dn}Z" fill="{d}" opacity=".55"/>'
    o += dune(345, 34, 4, '#f0975f', '#c4605a', 'd1') + dune(400, 48, 11, '#e07f50', '#9c4555', 'd2') + dune(460, 50, 19, '#b85a4c', '#66304f', 'd3')
    for n, (x, y) in enumerate(((742, 372), (782, 376), (820, 381))):   # camellos
        o += f'<g transform="translate({x},{y}) scale(.95)" fill="#4a2342"><path d="M-14,-10 Q-10,-20 -5,-14 Q0,-23 6,-14 Q10,-12 12,-14 L17,-24 L24,-23 L22,-19 L19,-19 L15,-6 L-13,-5Z"/><path d="M-12,-7h2.4l-.6,17h-2zM-7,-7h2.4l.6,17h-2zM8,-7h2.4l-.6,17h-2zM12,-8h2.4l.6,18h-2z"/></g>'
    return o + hill(line(520, 24, 6), '#3d1f42')


def faro():
    o = sky([(0, '#12214f'), (.3, '#3f5a94'), (.5, '#d98a92'), (.62, '#ffc79a')]) + stars(5, 60, 170) + glow(420, 320, 300, '#ffd9a8', .7)
    o += cloud(400, 150, 1.2, '#e59aa0', .4) + cloud(620, 200, .9, '#f0a9a0', .4)
    o += f'<defs>{grad("s2", [(0, "#c98391"), (.3, "#4a5a92"), (1, "#182452")])}<linearGradient id="ray" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#fff1bf" stop-opacity="0"/><stop offset="1" stop-color="#fff1bf" stop-opacity=".34"/></linearGradient><linearGradient id="ray2" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#fff1bf" stop-opacity=".34"/><stop offset="1" stop-color="#fff1bf" stop-opacity="0"/></linearGradient></defs><rect y="330" width="{W}" height="210" fill="url(#s2)"/>' + sparkle(440, 334, 460, '#ffdcb8', 8, 34, 160)
    o += '<path d="M770,152 L300,92 L300,176Z" fill="url(#ray)"/><path d="M770,152 L960,118 L960,176Z" fill="url(#ray2)"/>'
    o += '<path d="M960,540 L960,262 L905,256 L850,268 L800,262 L742,272 L716,300 L724,330 L690,362 L700,398 L650,436 L664,470 L600,540Z" fill="#33305f"/><path d="M960,540 L960,300 L900,300 L860,340 L880,380 L820,420 L840,470 L780,540Z" fill="#252350"/><path d="M742,272 L800,262 L850,268 L905,256 L960,262 L960,276 L900,270 L850,282 L800,276 L738,284Z" fill="#5f8a78"/>'
    o += '<g transform="translate(770,268)"><path d="M-15,0 L-10,-98 L10,-98 L15,0Z" fill="#fff6ee"/><path d="M3,0 L2,-98 L10,-98 L15,0Z" fill="#d8cdd8"/><path d="M-13.8,-24 L-12.4,-50 L12.4,-50 L13.8,-24Z M-11.4,-70 L-10.3,-92 L10.3,-92 L11.4,-70Z" fill="#e0525c"/><rect x="-14" y="-104" width="28" height="6" rx="2" fill="#3a3566"/><rect x="-8" y="-124" width="16" height="20" fill="#ffe9a0"/><path d="M-11,-124 L0,-138 L11,-124Z" fill="#e0525c"/></g>' + glow(770, 154, 60, '#fff6cf', .9)
    o += '<g transform="translate(812,264)"><rect width="42" height="22" y="-20" fill="#fff6ee"/><path d="M-4,-20 L21,-36 L46,-20Z" fill="#b8485a"/><rect x="8" y="-13" width="8" height="9" fill="#ffd98a"/><rect x="26" y="-13" width="8" height="9" fill="#ffd98a"/></g>'
    return o + bird(560, 190, 1, '#28305f') + bird(590, 176, .8, '#28305f') + hill(line(525, 18, 4), '#131a40')


SCENES = {'mar': mar, 'sierra': sierra, 'noche': noche, 'nieve': nieve, 'campo': campo, 'lago': lago, 'desierto': desierto, 'faro': faro}

if __name__ == '__main__':
    for k, fn in SCENES.items():
        with open(f'{sys.argv[1]}/{k}.svg', 'w') as fh:
            fh.write(f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">{fn()}</svg>')

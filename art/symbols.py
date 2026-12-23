"""Sanskriti's 3D symbols. Run headless:
blender -b --factory-startup -P art/symbols.py -- <out dir> [size] [samples] [names...]"""
import bpy, bmesh, math, sys, os
from mathutils import Vector, Matrix
argv = sys.argv[sys.argv.index("--")+1:]
OUT, SIZE, SAMPLES = argv[0], int(argv[1]) if len(argv) > 1 else 512, int(argv[2]) if len(argv) > 2 else 64
ONLY = argv[3:]
FONT = os.environ.get("SYMBOL_FONT", "")
pi, sin, cos = math.pi, math.sin, math.cos

# ---------- materials ----------
def lin(h):
    h = h.lstrip("#"); c = [int(h[i:i+2], 16)/255 for i in (0, 2, 4)]
    return [(x/12.92 if x <= .04045 else ((x+.055)/1.055)**2.4) for x in c] + [1]
MATS = {}
def mat(name):
    if name in MATS: return MATS[name]
    base, metal, rough, coat, emit = {
        "gold": ("#ffb52e", 1, .22, 0, 0), "darkgold": ("#c97a12", 1, .3, 0, 0), "silver": ("#dfe6f2", 1, .2, 0, 0),
        "copper": ("#e0743a", 1, .25, 0, 0), "ivory": ("#fff1d6", 0, .35, .6, 0), "cream": ("#ffe3ad", 0, .45, .3, 0),
        "saffron": ("#ff7a12", 0, .3, .8, 0), "red": ("#e3202f", 0, .3, .8, 0), "pink": ("#ff5c9a", 0, .35, .7, 0),
        "rose": ("#ffa6c6", 0, .35, .7, 0), "blue": ("#1f6bff", 0, .28, .8, 0), "navy": ("#1a1f7a", 0, .28, .8, 0),
        "teal": ("#00a99a", 0, .28, .8, 0), "green": ("#2fae4a", 0, .35, .6, 0), "leaf": ("#5fc447", 0, .4, .5, 0),
        "wood": ("#a3541d", 0, .4, .6, 0), "clay": ("#c65a2b", 0, .55, .2, 0), "stone": ("#3a3b46", 0, .25, .9, 0),
        "violet": ("#6a4bff", 0, .28, .8, 0), "white": ("#ffffff", 0, .3, .7, 0), "bead": ("#8b3b1a", 0, .35, .7, 0),
        "flame": ("#ff8a12", 0, .5, 0, 1.15), "flamecore": ("#ffe07a", 0, .5, 0, 1.6), "yellow": ("#ffd23a", 0, .3, .7, 0),
    }[name]
    m = bpy.data.materials.new(name); m.use_nodes = True
    b = next(n for n in m.node_tree.nodes if n.type == "BSDF_PRINCIPLED")
    b.inputs["Base Color"].default_value = lin(base); b.inputs["Metallic"].default_value = metal; b.inputs["Roughness"].default_value = rough
    b.inputs["Coat Weight"].default_value = coat; b.inputs["Coat Roughness"].default_value = .12
    if emit: b.inputs["Emission Color"].default_value = lin(base); b.inputs["Emission Strength"].default_value = emit
    MATS[name] = m; return m

# ---------- shapes (front view is the XZ plane, camera looks along +Y) ----------
def add(name, bm, m, smooth=True, bevel=0, sub=0, loc=(0,0,0), rot=(0,0,0), scale=(1,1,1)):
    me = bpy.data.meshes.new(name); bmesh.ops.recalc_face_normals(bm, faces=bm.faces); bm.to_mesh(me); bm.free()
    o = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(o)
    o.location, o.rotation_euler, o.scale = loc, rot, scale; me.materials.append(mat(m))
    for p in me.polygons: p.use_smooth = smooth
    if bevel:
        b = o.modifiers.new("b", "BEVEL"); b.width = bevel; b.segments = 4; b.limit_method = "ANGLE"; b.angle_limit = .6
    if sub:
        s = o.modifiers.new("s", "SUBSURF"); s.levels = s.render_levels = sub
    return o
def ball(r, m, loc=(0,0,0), scale=(1,1,1), rot=(0,0,0)):
    bm = bmesh.new(); bmesh.ops.create_uvsphere(bm, u_segments=48, v_segments=24, radius=r); return add("ball", bm, m, loc=loc, scale=scale, rot=rot)
def lathe(prof, m, steps=96, ridge=None, **k):
    """prof: [(radius, z)…], optional ridge(angle, t)->radius factor"""
    bm = bmesh.new(); rings = []
    for i, (r, z) in enumerate(prof):
        t = i/(len(prof)-1)
        rings.append([bm.verts.new((r*(ridge(a, t) if ridge else 1)*cos(a), r*(ridge(a, t) if ridge else 1)*sin(a), z)) for a in (2*pi*j/steps for j in range(steps))])
    for A, B in zip(rings, rings[1:]):
        for j in range(steps): bm.faces.new((A[j], A[(j+1) % steps], B[(j+1) % steps], B[j]))
    for R in (rings[0], rings[-1]):
        if (R[0].co-R[steps//2].co).length > 1e-4: bm.faces.new(R)
    bmesh.ops.remove_doubles(bm, verts=bm.verts, dist=1e-5)
    return add("lathe", bm, m, **k)
def spline(pts, n=14):
    P = [Vector(p) for p in pts]; P = [P[0]*2-P[1]] + P + [P[-1]*2-P[-2]]; out = []
    for i in range(1, len(P)-2):
        a, b, c, d = P[i-1:i+3]
        for s in range(n):
            t = s/n; out.append(.5*((2*b)+(c-a)*t+(2*a-5*b+4*c-d)*t*t+(3*b-a-3*c+d)*t**3))
    return out + [P[-2]]
def tube(pts, rad, m, smooth_path=True, seg=24, **k):
    """rad: number or f(t)"""
    P = spline(pts) if smooth_path and len(pts) > 2 else [Vector(p) for p in pts]
    f = rad if callable(rad) else (lambda t: rad); bm = bmesh.new(); rings = []; n0 = None
    for i, p in enumerate(P):
        d = (P[min(i+1, len(P)-1)]-P[max(i-1, 0)]).normalized()
        u = (n0 - d*n0.dot(d)).normalized() if n0 else d.orthogonal().normalized(); n0 = u; v = d.cross(u); r = max(f(i/(len(P)-1)), 1e-4)
        rings.append([bm.verts.new(p+(u*cos(a)+v*sin(a))*r) for a in (2*pi*j/seg for j in range(seg))])
    for A, B in zip(rings, rings[1:]):
        for j in range(seg): bm.faces.new((A[j], A[(j+1) % seg], B[(j+1) % seg], B[j]))
    bm.faces.new(rings[0]); bm.faces.new(rings[-1]); return add("tube", bm, m, **k)
def ring(R, r, m, axis="y", **k):
    pts = [(R*cos(2*pi*i/96), 0, R*sin(2*pi*i/96)) if axis == "y" else (R*cos(2*pi*i/96), R*sin(2*pi*i/96), 0) for i in range(97)]
    return tube(pts, r, m, smooth_path=False, **k)
def plate(outline, depth, m, bevel=.04, y=0, **k):
    """outline: [(x, z)…] extruded along y"""
    bm = bmesh.new(); f = bm.faces.new([bm.verts.new((x, y-depth/2, z)) for x, z in outline])
    r = bmesh.ops.extrude_face_region(bm, geom=[f]); bmesh.ops.translate(bm, vec=(0, depth, 0), verts=[v for v in r["geom"] if isinstance(v, bmesh.types.BMVert)])
    bmesh.ops.triangulate(bm, faces=[g for g in bm.faces if len(g.verts) > 4])
    o = add("plate", bm, m, smooth=False, **k)
    if bevel: b = o.modifiers.new("b", "BEVEL"); b.width = bevel; b.segments = 4; b.limit_method = "ANGLE"; b.angle_limit = .7; b.harden_normals = False
    return o
def petal(L, W, m, cup=.3, curl=.35, **k):
    bm = bmesh.new(); nu, nv = 14, 10; g = []
    for i in range(nu+1):
        t = i/nu; w = W*(sin(pi*t**.72)**.8 if 0 < t < 1 else 0) + (W*.22 if i == 0 else 0); row = []
        for j in range(nv+1):
            s = j/nv*2-1; row.append(bm.verts.new((s*w, -cup*W*(1-s*s)*sin(pi*min(t*1.1, 1)) + curl*t*t*L, t*L)))
        g.append(row)
    for A, B in zip(g, g[1:]):
        for j in range(nv): bm.faces.new((A[j], A[j+1], B[j+1], B[j]))
    bmesh.ops.remove_doubles(bm, verts=bm.verts, dist=1e-4); o = add("petal", bm, m, **k)
    s = o.modifiers.new("t", "SOLIDIFY"); s.thickness = .05; s = o.modifiers.new("s", "SUBSURF"); s.levels = s.render_levels = 1; return o
def group(objs, loc=(0,0,0), rot=(0,0,0), scale=1):
    M = Matrix.Translation(loc) @ Matrix.Rotation(rot[1], 4, "Y") @ Matrix.Rotation(rot[0], 4, "X") @ Matrix.Rotation(rot[2], 4, "Z") @ Matrix.Scale(scale, 4)
    bpy.context.view_layer.update()
    for o in objs: o.matrix_world = M @ o.matrix_world
    return objs
def flame(x=0, y=0, z=0, s=1):
    p = [(0,0),(.17,.08),(.25,.24),(.22,.42),(.12,.62),(.04,.82),(0,.92)]
    p = [(max(v.x,0),v.z) for v in spline([(a,0,b) for a,b in p],8)]
    return [lathe([(r*s, h*s) for r, h in p], "flame", loc=(x,y,z)), lathe([(r*s*.55, h*s*.6) for r, h in p], "flamecore", loc=(x,y-.2*s,z+.05*s))]
def arc(R, a0, a1, n=20, y=0, cx=0, cz=0): return [(cx+R*cos(a0+(a1-a0)*i/n), y, cz+R*sin(a0+(a1-a0)*i/n)) for i in range(n+1)]

# ---------- the symbols, each about 3 units tall ----------
def trishul():
    o = [tube([(0,0,-1.7),(0,0,.35)], .085, "gold")]
    o += [tube([(0,0,.3),(0,0,1.0),(0,0,1.75)], lambda t: .1+.09*sin(pi*min(t*1.25,1)) if t < .8 else .1*(1-t)/.2, "gold")]
    for s in (-1, 1): o.append(tube([(0,0,.32),(s*.42,0,.3),(s*.68,0,.62),(s*.62,0,1.02),(s*.78,0,1.45)], lambda t: .1+.05*sin(pi*t) if t < .75 else .15*(1-t)/.25*.8, "gold"))
    o += [ball(.17,"gold",(0,0,.3)), ball(.12,"darkgold",(0,0,-1.7))]
    d = [lathe([(.36,-.4),(.38,-.36),(.13,0),(.38,.36),(.36,.4)], "red", rot=(0,pi/2,0)), ring(.375,.045,"gold",axis="z",loc=(-.38,0,0),rot=(0,pi/2,0)), ring(.375,.045,"gold",axis="z",loc=(.38,0,0),rot=(0,pi/2,0)), ring(.14,.05,"gold",axis="z",rot=(0,pi/2,0))]
    d += [tube([(0,-.1,.1),(.1,-.35,-.25),(.05,-.35,-.45)],.025,"cream"), ball(.075,"cream",(.05,-.35,-.5))]
    return group(o + group(d, (0,-.18,-.35), (0,.18,0), .95), rot=(0,.16,0))
def modak():
    p = [(0,-1.0),(.75,-1.0),(1.12,-.72),(1.2,-.35),(1.05,.08),(.72,.46),(.4,.78),(.2,1.08),(.1,1.32),(0,1.42)]
    P = [(v.x, v.z) for v in spline([(a,0,b) for a,b in p], 8)]; P = [(max(a,0),b) for a,b in P]
    o = [lathe(P, "cream", steps=240, ridge=lambda a,t: 1+.055*sin(pi*min(t*1.15,1))*(abs(sin(a*7))*2-1))]
    o += [lathe([(0,-1.12),(1.5,-1.12),(1.62,-1.0),(1.62,-.94),(1.4,-1.02),(0,-1.02)], "gold")]
    for i,(x,y) in enumerate(((-1.12,-.75),(1.1,-.78),(.25,-1.25))):
        for j in range(5): o.append(petal(.3,.12,"red",loc=(x,y,-.93),rot=(-1.1,0,2*pi*j/5)))
        o.append(ball(.07,"yellow",(x,y,-.86)))
    return o
def gada():
    P = [(v.x,v.z) for v in spline([(.12,0,.2),(.3,0,.26),(.72,0,.55),(.86,0,.95),(.7,0,1.36),(.34,0,1.6),(.16,0,1.7)],8)]
    o = [lathe(P,"gold",steps=240,ridge=lambda a,t:1+.05*sin(pi*t)*(abs(cos(a*6))*2-1)), lathe([(.2,1.62),(.24,1.7),(.14,1.8),(.13,1.86),(.03,2.12),(0,2.14)],"saffron")]
    o += [lathe([(.13,-1.7),(.12,.25)],"darkgold")] + [ring(r,.05,"gold",axis="z",loc=(0,0,z)) for r,z in ((.3,.22),(.17,.05),(.15,-.5),(.15,-1.1))]
    o += [ball(.21,"saffron",(0,0,-1.75)), tube([(-.12,-.1,-.55),(-.12,-.13,-1.05)],.03,"red")]
    o += [ring(.875,.05,"red",axis="z",loc=(0,0,.95))]
    return group(o,(0,0,-.05),(0,.62,0),.98)
def flute():
    o = [lathe([(.15,-1.75),(.17,-1.72),(.17,1.72),(.15,1.75)],"yellow")]
    o += [ring(.175,.045,"red",axis="z",loc=(0,0,z)) for z in (-1.6,-1.5,1.2,1.3,1.6)] + [ball(.06,"stone",(0,-.155,z),(1,.35,1)) for z in (-1.1,-.8,-.5,-.2,.1,.75)]
    group(o,(0,0,-.35),(0,1.02,0))
    def drop(w,h,m,y,z): return plate([(w*sin(a)*(1-.28*cos(a)), z+h*-cos(a)) for a in (2*pi*i/56 for i in range(56))],.07,m,.025,y)
    f = [drop(.72,.98,"green",0,.55),drop(.58,.78,"leaf",-.07,.5),drop(.45,.56,"gold",-.14,.42),drop(.34,.4,"teal",-.21,.36),drop(.2,.24,"navy",-.28,.3)]
    f += [tube([(0,.02,.4),(.03,.02,-.8),(-.1,.02,-1.6)],.035,"darkgold")]
    for i in range(9):
        a = -1.15+2.3*i/8; f.append(tube([(sin(a)*.6,.03,.55+cos(a)*.75),(sin(a)*.98,.05,.55+cos(a)*1.16)],lambda t:.035*(1-t*.7),"green"))
    return o + group(f,(.1,-.32,.35),(0,-.28,0),.98)
def bow():
    o = [tube([(-.1,0,1.75),(.12,0,1.55),(.62,0,1.0),(.62,0,.45),(.42,0,0),(.62,0,-.45),(.62,0,-1.0),(.12,0,-1.55),(-.1,0,-1.75)],lambda t:.05+.09*sin(pi*t),"gold")]
    o += [tube([(-.05,0,1.7),(-.95,0,0)],.02,"ivory"),tube([(-.05,0,-1.7),(-.95,0,0)],.02,"ivory")]
    o += [tube([(.42,0,-.28),(.42,0,.28)],.15,"red"),tube([(-1.0,-.06,0),(1.35,-.06,0)],.045,"wood")]
    o += [plate([(1.3,-.22),(1.85,0),(1.3,.22),(1.42,0)],.1,"silver",.03,-.06)]
    for s in (-1,1): o.append(plate([(-1.05,0),(-.7,0),(-.85,s*.22),(-1.25,s*.22)],.05,"saffron",.015,-.06))
    return group(o,(-.2,0,0),(0,-.5,0),1.0)
def chakra():
    o = [ring(1.12,.13,"gold"),ring(.86,.05,"red"),ring(.34,.09,"gold"),ball(.24,"red",scale=(1,.6,1)),ball(.1,"gold",(0,-.16,0))]
    for i in range(16):
        a = 2*pi*i/16; c,s = cos(a),sin(a); f = lambda x,z:(x*c-z*s,x*s+z*c); o.append(plate([f(1.15,-.17),f(1.58,.1),f(1.18,.17)],.13,"gold",.035))
    for i in range(8):
        a = 2*pi*i/8; o.append(tube([(cos(a)*.34,0,sin(a)*.34),(cos(a)*1.08,0,sin(a)*1.08)],lambda t:.045+.035*sin(pi*t),"gold"))
    return group(o,rot=(0,.1,.35))
def lotus():
    o = []
    for n,L,W,tilt,m,z in ((8,1.55,.52,1.12,"pink",-.62),(8,1.5,.5,.76,"rose",-.6),(7,1.4,.46,.42,"pink",-.56),(5,1.2,.38,.17,"rose",-.5)):
        for i in range(n):
            a = 2*pi*(i+(.5 if m=="rose" else 0))/n; p = petal(L,W,m,.5,-.2); p.matrix_world = Matrix.Translation((0,0,z)) @ Matrix.Rotation(a,4,"Z") @ Matrix.Rotation(-tilt,4,"X"); o.append(p)
    return o+[lathe([(0,-.5),(.3,-.45),(.36,-.05),(.3,0),(0,0)],"yellow")]
def veena():
    o = [tube([(0,0,-.9),(0,0,1.45)],.13,"wood"),plate([(-.13,-.75),(.13,-.75),(.11,1.4),(-.11,1.4)],.06,"darkgold",.015,-.14)]
    o += [ball(.72,"wood",(0,0,-1.05),(1,.75,1)),lathe([(0,0),(.6,0),(.62,.05),(0,.09)],"cream",loc=(0,-.42,-1.05),rot=(pi/2,0,0)),ring(.62,.045,"gold",loc=(0,-.45,-1.05)),ball(.42,"clay",(0,.3,1.05),(1,.85,1)),ring(.2,.05,"gold",axis="z",loc=(0,.15,1.05),rot=(pi/2,0,0))]
    o += [tube([(0,0,1.42),(0,-.05,1.65),(.16,-.1,1.78),(.24,-.1,1.62),(.12,-.1,1.55)],lambda t:.12-.05*t,"gold")]
    for i,x in enumerate((-.06,-.02,.02,.06)): o.append(tube([(x,-.2,1.4),(x,-.55,-1.15)],.009,"silver",smooth_path=False))
    for z in (.3,.6,.9,1.2):
        for s in (-1,1): o.append(tube([(s*.1,0,z),(s*.36,0,z)],.035,"ivory")); o.append(ball(.07,"red",(s*.38,0,z)))
    for i in range(9): o.append(tube([(-.13,-.18,-.6+i*.22),(.13,-.18,-.6+i*.22)],.018,"gold"))
    o += [plate([(-.22,-1.2),(.22,-1.2),(.2,-1.1),(-.2,-1.1)],.14,"ivory",.02,-.5)]
    return group(o,rot=(0,.5,0),scale=1.0)
def sun():
    o = [ball(.92,"yellow",scale=(1,.42,1)),ring(.92,.07,"gold")]
    for i in range(16):
        a = 2*pi*i/16; c,s = cos(a),sin(a); f = lambda x,z:(x*c-z*s,x*s+z*c); L = 1.72 if i%2==0 else 1.45
        o.append(plate([f(1.04,-.16),f(L,0),f(1.04,.16)],.2,"saffron" if i%2==0 else "gold",.05))
    return o+[ring(.6,.03,"saffron",loc=(0,-.3,0)),ring(.2,.05,"saffron",loc=(0,-.385,0))]
def sword():
    out = [(-.15,-.75),(-.17,.2),(-.1,.9),(.12,1.45),(.5,1.85),(.42,1.3),(.24,.7),(.17,0),(.15,-.75)]
    P = [(v.x,v.z) for v in spline([(a,0,b) for a,b in out],6)]
    o = [plate(P,.1,"silver",.04),plate([(-.03,-.7),(.03,-.7),(.07,.5),(.0,.5)],.13,"gold",.01)]
    o += [tube([(-.55,0,-.62),(-.3,0,-.8),(0,0,-.82),(.3,0,-.8),(.55,0,-.62)],lambda t:.07+.05*sin(pi*t),"gold"),ball(.1,"gold",(-.56,0,-.6)),ball(.1,"gold",(.56,0,-.6)),lathe([(.1,-1.45),(.13,-1.2),(.1,-.85)],"red"),ball(.19,"gold",(0,0,-1.55)),ball(.09,"red",(0,-.12,-.82))]
    return group(o,(-.12,0,0),(0,.32,0))
def crescent():
    a0 = .75; out = [(1.4*cos(a),1.4*sin(a)) for a in (a0+(2*pi-2*a0)*i/60 for i in range(61))]; e = out[0]
    c = .62; r = math.hypot(e[0]-c,e[1]); b0 = math.atan2(e[1],e[0]-c); inn = [(c+r*cos(b),r*sin(b)) for b in ((2*pi-b0)+(2*b0-2*pi)*i/60 for i in range(1,60))]
    o = [plate(out+inn,.42,"ivory",.12)]
    def star(x,z,s): return plate([(x+(s if i%2==0 else s*.42)*sin(pi*i/5),z+(s if i%2==0 else s*.42)*cos(pi*i/5)) for i in range(10)],.16,"gold",.03)
    return group(o,(.15,0,0),(0,-.5,0))+[star(.62,.55,.34),star(1.15,-.15,.2),star(.45,-.45,.15)]
def diya():
    p = [(0,-1.05),(.42,-1.05),(.5,-.98),(.62,-.85),(1.08,-.5),(1.32,-.08),(1.36,0),(1.24,.0),(1.0,-.35),(0,-.42)]
    P = [(max(v.x,0),v.z) for v in spline([(a,0,b) for a,b in p],5)]
    spout = lambda a,t: 1+.3*max(0,cos(a+pi/2))**14*min(1,t*1.6)
    o = [lathe(P,"clay",ridge=spout),lathe([(0,-.24),(1.16,-.24),(1.17,-.16),(0,-.15)],"yellow",ridge=spout),tube([(0,-.3,-.12),(0,-1.1,-.02),(0,-1.45,.16)],.055,"ivory")]
    for i in range(18):
        a = 2*pi*i/18; r=1.17; o.append(ball(.055,"yellow",(r*cos(a),r*sin(a),-.32)))
    return o+flame(0,-1.45,.14,1.55)
def bell():
    P = [(v.x,v.z) for v in spline([(1.0,0,-1.05),(.98,0,-.92),(.72,0,-.55),(.6,0,.05),(.5,0,.42),(.26,0,.6),(.08,0,.64)],6)]
    o = [lathe(P,"gold"),ring(.99,.075,"gold",axis="z",loc=(0,0,-1.0)),ring(.7,.035,"darkgold",axis="z",loc=(0,0,-.5)),ring(.63,.03,"darkgold",axis="z",loc=(0,0,-.1)),ball(.2,"darkgold",(0,-.1,-1.2)),tube([(0,0,-.2),(0,-.1,-1.1)],.05,"darkgold")]
    o += [lathe([(.1,.6),(.16,.72),(.1,.84),(.17,1.0),(.09,1.16),(.12,1.3),(.05,1.36)],"gold"),ring(.17,.06,"gold",loc=(0,0,1.53))]
    return group(o,rot=(0,-.24,0))
def mala():
    o = []; n = 34
    for i in range(n):
        a = -pi/2+.17+(2*pi-.34)*i/(n-1); o.append(ball(.135,"bead" if i%9 else "gold",(1.15*cos(a),.05*sin(a*3),.42+1.12*sin(a)),(1,1,.92)))
    o += [ball(.2,"gold",(0,0,-.82)),ball(.11,"red",(0,0,-1.03)),lathe([(.06,-1.08),(.15,-1.16),(.1,-1.24),(.2,-1.72),(0,-1.72)],"red",ridge=lambda a,t:1+.08*sin(a*14)*t)]
    return o
def book():
    P = lambda s:[(0,-.72)]+[(s*x,z) for x,z in ((.45,-.6),(1.0,-.62),(1.5,-.75),(1.5,.75),(1.0,.88),(.45,.9))]+[(0,.78)]
    o = []
    for s in (-1,1):
        o += [plate([(s*0,-.86),(s*1.64,-.86),(s*1.64,.86),(s*0,.86)],.1,"red",.03,.18),plate(P(s),.26,"ivory",.03,0)]
        for z in (.5,.25,0,-.25): o.append(tube([(s*.28,-.14,z),(s*1.22,-.14,z-.03)],.022,"darkgold"))
    o += [tube([(0,-.16,.8),(.03,-.18,0),(.12,-.18,-1.2)],.05,"saffron")]
    return group(o,(0,0,0),(.22,0,0),1.0)
def kalash():
    P = [(v.x,v.z) for v in spline([(.5,0,-1.35),(.55,0,-1.25),(.9,0,-.9),(1.08,0,-.42),(.9,0,.05),(.55,0,.26),(.52,0,.4),(.72,0,.52)],6)]
    o = [lathe(P,"copper"),ring(.72,.05,"gold",axis="z",loc=(0,0,.52)),ring(.54,.04,"red",axis="z",loc=(0,0,.32)),ring(.54,.04,"yellow",axis="z",loc=(0,0,.24))]
    for i in range(9):
        a = 2*pi*i/9; p = petal(1.0,.25,"green",.2,.25); p.matrix_world = Matrix.Translation((.34*cos(a),.34*sin(a),.46)) @ Matrix.Rotation(a-pi/2,4,"Z") @ Matrix.Rotation(-.95,4,"X"); o.append(p)
    P = [(v.x,v.z) for v in spline([(0,0,.42),(.42,0,.55),(.52,0,.9),(.36,0,1.28),(.12,0,1.5),(0,0,1.68)],6)]
    o += [lathe([(max(a,0),b) for a,b in P],"wood",ridge=lambda a,t:1+.02*sin(a*22)),ring(.5,.05,"red",axis="z",loc=(0,0,.86))]
    for i in range(40):
        a = 2*pi*i/40; d = .13*abs(sin(a*2.5)); z = -.06-d*1.9; R = .93+d*.9; o.append(ball(.085,"saffron" if i%2 else "yellow",(R*cos(a),R*sin(a),z)))
    return o
def tulsi():
    o = [lathe([(.85,-1.6),(.85,-1.45),(.62,-1.4),(.58,-.75),(.78,-.68),(.82,-.5),(.68,-.5),(.6,-.6),(0,-.6)],"saffron",steps=4,smooth=False,bevel=.05,rot=(0,0,pi/4+.35))]
    import random; rnd = random.Random(7)
    for i in range(7):
        a = 2*pi*i/7; h = .7+.75*rnd.random(); top = (cos(a)*.6*(1.5-h*.6),sin(a)*.5,h); o.append(tube([(0,0,-.6),(top[0]*.35,top[1]*.35,h*.4),top],.035,"wood"))
        for j in range(4):
            t = .3+.7*j/3
            for s in range(3):
                b = a+s*2.1+j; p = petal(.5,.2,"green" if (i+j)%2 else "leaf",.3,.3)
                p.matrix_world = Matrix.Translation((top[0]*t,top[1]*t,-.6+(h+.6)*t)) @ Matrix.Rotation(b,4,"Z") @ Matrix.Rotation(-1.05,4,"X"); o.append(p)
        o.append(tube([top,(top[0]*1.05,top[1],h+.34)],lambda t:.07*(1-t)+.01,"violet"))
    return o
def shivling():
    P = [(0,1.15)]+[(.62*sin(a),.55+.6*cos(a)) for a in (pi/2*i/12 for i in range(1,13))]+[(.62,-.4)]
    o = [lathe(P,"stone"),lathe([(0,-.42),(1.1,-.42),(1.28,-.3),(1.28,-.18),(1.14,-.14),(.8,-.3),(.6,-.3)],"stone"),lathe([(.55,-1.3),(1.05,-1.3),(1.05,-1.12),(.7,-1.0),(.68,-.6),(1.05,-.42),(.5,-.4)],"stone")]
    o += [plate([(.9,-.4),(1.75,-.36),(1.75,-.18),(.9,-.16)],.36,"stone",.05)]
    for dz in (-.12,0,.12): o.append(tube([(.64*cos(a),.64*sin(a),.42+dz) for a in (-pi/2-.75+1.5*i/16 for i in range(17))],.028,"ivory",smooth_path=False))
    o += [ball(.085,"red",(0,-.64,.42),(1,.5,1.3)),ring(.63,.05,"gold",axis="z",loc=(0,0,-.05))]
    for s,a in ((.5,-.5),(.5,0),(.5,.5)): p = petal(.55,.17,"green",.2,.1); p.matrix_world = Matrix.Translation((0,-.15,1.12)) @ Matrix.Rotation(a*1.8,4,"Y") @ Matrix.Rotation(-.55,4,"X"); o.append(p)
    return o
def planets():
    o = [ball(.62,"yellow"),ring(1.05,.02,"gold",axis="z"),ring(1.62,.02,"gold",axis="z")]
    for i,(R,r,m,a) in enumerate(((1.05,.2,"red",3.6),(1.05,.17,"green",5.6),(1.05,.16,"white",1.2),(1.62,.27,"blue",4.35),(1.62,.24,"saffron",5.5),(1.62,.2,"stone",2.9),(1.62,.22,"pink",.5),(1.62,.18,"violet",1.8))): o.append(ball(r,m,(R*cos(a),R*sin(a),0)))
    return group(o,rot=(.62,.28,0),scale=.98)
def saturn():
    o = [ball(1.0,"navy"),lathe([(1.35,-.03),(1.78,-.03),(1.78,.03),(1.35,.03),(1.35,-.03)],"gold"),lathe([(1.18,-.02),(1.28,-.02),(1.28,.02),(1.18,.02),(1.18,-.02)],"silver")]
    return group(o,rot=(.38,.36,0),scale=.98)
def shankh():
    P = [(v.x,v.z) for v in spline([(.02,0,1.75),(.16,0,1.5),(.34,0,1.22),(.6,0,.95),(.98,0,.55),(1.05,0,.15),(.86,0,-.35),(.52,0,-.9),(.26,0,-1.4),(.15,0,-1.75)],16)]
    steps, n = 128, len(P); bm = bmesh.new(); rings = []
    for i,(r,z) in enumerate(P):
        t = i/(n-1); amp = .16*max(0,1-abs(t-.27)/.27) if t<.54 else 0
        rings.append([bm.verts.new((r*(1+amp*sin(a+t*2*pi*7.5))*cos(a),r*(1+amp*sin(a+t*2*pi*7.5))*sin(a),z)) for a in (2*pi*j/steps for j in range(steps))])
    for A,B in zip(rings,rings[1:]):
        for j in range(steps): bm.faces.new((A[j],A[(j+1)%steps],B[(j+1)%steps],B[j]))
    bm.faces.new(rings[0]); bm.faces.new(rings[-1]); o = [add("shell",bm,"ivory")]
    slit = [(.42,-.93,.42),(.6,-.8,.1),(.5,-.72,-.4),(.27,-.5,-.95),(.12,-.24,-1.5)]
    o += [tube(slit,lambda t:.03+.1*sin(pi*min(1,t*.9+.08)),"pink"),tube([(x+.17,y+.06,z) for x,y,z in slit],lambda t:.05+.07*sin(pi*t),"ivory"),tube([(x-.17,y,z) for x,y,z in slit],lambda t:.04+.04*sin(pi*t),"ivory")]
    o += [ring(.2,.06,"gold",axis="z",loc=(0,0,-1.6)),lathe([(.17,-1.9),(.2,-1.62),(.16,-1.6)],"gold"),lathe([(.2,1.42),(.12,1.72),(0,1.9)],"gold")]
    return group(o,rot=(0,.5,0),scale=.98)
def dholak():
    P = [(v.x,v.z) for v in spline([(.66,0,-1.2),(.86,0,-.6),(.92,0,0),(.8,0,.6),(.56,0,1.2)],8)]
    o = [lathe(P,"red"),lathe([(0,-1.24),(.62,-1.24),(.66,-1.2)],"cream"),lathe([(0,1.24),(.52,1.24),(.56,1.2)],"cream"),ring(.68,.07,"gold",axis="z",loc=(0,0,-1.18)),ring(.58,.07,"gold",axis="z",loc=(0,0,1.18)),lathe([(0,1.26),(.24,1.26)],"stone")]
    n = 10; R = lambda z: next(P[i][0] for i in range(len(P)) if P[i][1] >= z-1e-6)+.03
    for i in range(n):
        for s in (0,1):
            a0 = 2*pi*i/n; a1 = a0+(pi/n)*(1 if s else -1); pts = [(R(z)*cos(a0+(a1-a0)*(z+1.1)/2.2),R(z)*sin(a0+(a1-a0)*(z+1.1)/2.2),z) for z in (-1.1+2.2*k/12 for k in range(13))]; o.append(tube(pts,.02,"ivory",smooth_path=False))
    return group(o,rot=(.38,1.12,0),scale=1.05)
def om():
    cu = bpy.data.curves.new("om","FONT"); cu.body = "ॐ"; cu.font = bpy.data.fonts.load(FONT); cu.align_x = "CENTER"; cu.align_y = "CENTER"; cu.extrude = .22; cu.bevel_depth = .055; cu.bevel_resolution = 5; cu.size = 3.2
    t = bpy.data.objects.new("om",cu); bpy.context.collection.objects.link(t); t.rotation_euler = (pi/2,0,0); cu.materials.append(mat("gold"))
    bpy.context.view_layer.update(); c = sum((Vector(b) for b in t.bound_box),Vector())/8; d = max(t.dimensions.x,t.dimensions.y); k = 3.0/d; t.scale = (k,)*3; bpy.context.view_layer.update(); t.location -= t.matrix_world @ c; return [t]
def coins():
    o = []
    for x,y,n in ((-.55,.1,5),(.6,.25,3),(.12,-.6,2)):
        for i in range(n): o += [lathe([(0,-.1),(.6,-.1),(.64,-.06),(.64,.06),(.6,.1),(0,.1)],"gold",loc=(x+.03*(i%2),y,-1.1+.23*i))]
    o += [lathe([(0,-.09),(.8,-.09),(.85,-.05),(.85,.05),(.8,.09),(0,.09)],"gold",loc=(.38,-.2,.72),rot=(pi/2-.05,0,.3)),ring(.66,.035,"darkgold",loc=(.4,-.31,.72),rot=(0,0,.3))]
    return o
SYM = dict(trishul=trishul,modak=modak,gada=gada,flute=flute,bow=bow,chakra=chakra,lotus=lotus,veena=veena,sun=sun,sword=sword,crescent=crescent,diya=diya,bell=bell,mala=mala,book=book,kalash=kalash,tulsi=tulsi,shivling=shivling,planets=planets,saturn=saturn,shankh=shankh,dholak=dholak,om=om,coins=coins)

# ---------- studio ----------
def studio():
    sc = bpy.context.scene; sc.render.engine = "CYCLES"; cy = sc.cycles; cy.samples = SAMPLES; cy.use_denoising = True
    try:
        pr = bpy.context.preferences.addons["cycles"].preferences; pr.compute_device_type = "METAL"; pr.get_devices(); [setattr(d,"use",True) for d in pr.devices]; cy.device = "GPU"
    except Exception as e: print("cpu", e)
    sc.render.resolution_x = sc.render.resolution_y = SIZE; sc.render.film_transparent = True; sc.render.image_settings.file_format = "PNG"; sc.render.image_settings.color_mode = "RGBA"
    sc.view_settings.view_transform = "Standard"
    w = bpy.data.worlds.new("w"); sc.world = w; w.use_nodes = True; nt = w.node_tree; bg = next(n for n in nt.nodes if n.type == "BACKGROUND")
    g = nt.nodes.new("ShaderNodeTexGradient"); tc = nt.nodes.new("ShaderNodeTexCoord"); mp = nt.nodes.new("ShaderNodeMapping"); mp.inputs["Rotation"].default_value = (0,pi/2,0); mp.inputs["Location"].default_value = (.5,0,0); mp.inputs["Scale"].default_value = (.5,.5,.5)
    cr = nt.nodes.new("ShaderNodeValToRGB"); cr.color_ramp.elements[0].color = (.16,.07,.03,1); cr.color_ramp.elements[1].color = (1,.93,.84,1); L = nt.links
    L.new(tc.outputs["Generated"],mp.inputs["Vector"]); L.new(mp.outputs["Vector"],g.inputs["Vector"]); L.new(g.outputs["Color"],cr.inputs["Fac"]); L.new(cr.outputs["Color"],bg.inputs["Color"]); bg.inputs["Strength"].default_value = .55
    def area(loc,size,e,col):
        l = bpy.data.lights.new("a","AREA"); l.size = size; l.energy = e; l.color = col; o = bpy.data.objects.new("a",l); bpy.context.collection.objects.link(o); o.location = loc; o.rotation_euler = (-Vector(loc)).to_track_quat("-Z","Y").to_euler()
    area((-4,-5,5.5),3.5,520,(1,.95,.88)); area((5,-3,1.5),2.5,190,(1,.72,.5)); area((1.5,4,4),3,420,(1,.86,.7)); area((0,-6,-3),4,70,(.8,.85,1))
    c = bpy.data.cameras.new("c"); c.type = "PERSP"; c.lens = 85; co = bpy.data.objects.new("c",c); bpy.context.collection.objects.link(co); sc.camera = co; return co
def frame(cam, objs):
    bpy.context.view_layer.update(); dg = bpy.context.evaluated_depsgraph_get(); pts = []
    for o in objs:
        e = o.evaluated_get(dg); me = e.to_mesh(); pts += [e.matrix_world @ v.co for v in me.vertices]; e.to_mesh_clear()
    d = Vector((0,-1,.3)).normalized(); cam.rotation_euler = (-d).to_track_quat("-Z","Y").to_euler(); R = cam.rotation_euler.to_matrix().transposed(); q = [R @ p for p in pts]
    x = [min(p.x for p in q),max(p.x for p in q)]; y = [min(p.y for p in q),max(p.y for p in q)]; half = max(x[1]-x[0],y[1]-y[0])/2; zc = max(p.z for p in q)
    dist = half*1.07/math.tan(cam.data.angle/2); cam.location = cam.rotation_euler.to_matrix() @ Vector(((x[0]+x[1])/2,(y[0]+y[1])/2,zc*.55+dist))
for name in ONLY or SYM:
    bpy.ops.wm.read_factory_settings(use_empty=True); MATS.clear(); cam = studio(); objs = SYM[name](); frame(cam, objs)
    bpy.context.scene.render.filepath = os.path.join(OUT, name+".png"); bpy.ops.render.render(write_still=True); print("DONE", name, flush=True)

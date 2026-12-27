import itertools, sys
PIECES = {
 "L1": [(0,0),(4,0),(2,2)],
 "L2": [(0,0),(2,2),(0,4)],
 "M":  [(4,2),(4,4),(2,4)],
 "S1": [(4,0),(4,2),(3,1)],
 "S2": [(2,2),(3,3),(1,3)],
 "SQ": [(2,2),(3,1),(4,2),(3,3)],
 "PL": [(0,4),(1,3),(3,3),(2,4)],
}
def inside(poly, px, py):
    # nuqta ko'pburchak ichida (ray casting); chegaradan uzoq nuqtalar uchun yetarli
    c=False; n=len(poly)
    for i in range(n):
        x1,y1=poly[i]; x2,y2=poly[(i+1)%n]
        if (y1>py)!=(y2>py):
            xi=x1+(py-y1)*(x2-x1)/(y2-y1)
            if px<xi: c=not c
    return c
CENT={0:(0.5,0.2),1:(0.8,0.5),2:(0.5,0.8),3:(0.2,0.5)}
def cells(poly):
    xs=[p[0] for p in poly]; ys=[p[1] for p in poly]
    out=set()
    for x in range(min(xs),max(xs)):
        for y in range(min(ys),max(ys)):
            for q,(cx,cy) in CENT.items():
                if inside(poly,x+cx,y+cy): out.add((x,y,q))
    return frozenset(out)
def norm(poly):
    mx=min(p[0] for p in poly); my=min(p[1] for p in poly)
    return tuple((x-mx,y-my) for x,y in poly)
def orients(poly, flip):
    res=set(); out=[]
    base=[poly]+([[(-x,y) for x,y in poly]] if flip else [])
    for b in base:
        p=b
        for _ in range(4):
            p=[(-y,x) for x,y in p]
            n=norm(p)
            c=cells(n)
            if c not in res: res.add(c); out.append(n)
    return out
ORI={k:orients(v, k=="PL") for k,v in PIECES.items()}
assert sum(len(cells(v)) for v in PIECES.values())==64
def solve(target_poly):
    target=cells(target_poly)
    assert len(target)==64, len(target)
    xs=[p[0] for p in target_poly]; ys=[p[1] for p in target_poly]
    W,H=max(xs),max(ys)
    options={}
    for k,os in ORI.items():
        opts=[]
        for o in os:
            ow=max(p[0] for p in o); oh=max(p[1] for p in o)
            for dx in range(0,W-ow+1):
                for dy in range(0,H-oh+1):
                    pl=[(x+dx,y+dy) for x,y in o]
                    c=cells(pl)
                    if c<=target: opts.append((pl,c))
        options[k]=opts
    order=sorted(PIECES, key=lambda k: len(options[k]))
    sol={}
    def bt(i, used):
        if i==len(order): return used==target
        k=order[i]
        for pl,c in options[k]:
            if not (c & used):
                sol[k]=pl
                if bt(i+1, used|c): return True
        return False
    return dict(sol) if bt(0, frozenset()) else None
CANDIDATES = {
 "square": [(0,0),(4,0),(4,4),(0,4)],
 "triangle": [(0,0),(8,0),(4,4)],
 "house": [(2,0),(4,2),(4,5),(0,5),(0,2)],
 "rectangle": [(0,0),(8,0),(8,2),(0,2)],
 "boat": [(0,4),(2,4),(4,2),(6,4),(8,4),(6,6),(2,6)],
 "arrow": [(0,1),(4,1),(4,0),(6,2),(4,4),(4,3),(0,3)],
 "trapezoid": [(0,0),(6,0),(8,2),(... ) ] if False else [(2,0),(6,0),(8,2),(0,2)],
 "rocket": [(1,0),(2,0),(3,1),(3,6),(0,6),(0,1)] ,
 "parallelogram": [(0,0),(6,0),(8,2),(2,2)],
}
if __name__=="__main__":
    import json
    found={}
    for name,poly in CANDIDATES.items():
        try:
            s=solve(poly)
        except AssertionError as e:
            print(name,"area cells",e); continue
        print(name, "OK" if s else "yo'q")
        if s: found[name]={"target":poly,"solution":s}
    json.dump(found, open("/tmp/claude-1000/tg/found.json","w"))

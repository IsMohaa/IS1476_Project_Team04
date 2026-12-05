import matplotlib; matplotlib.use("Agg")
import matplotlib.pyplot as plt
O="/tmp/claude-0/s/774211820694/scratchpad/D7work/figs/"
plt.rcParams.update({"font.family":"DejaVu Sans","font.size":9,"axes.edgecolor":"#cfcfcf","text.color":"#191919","axes.labelcolor":"#666666","xtick.color":"#666666","ytick.color":"#191919"})
B,OR="#257de0","#f47230"
# Fig 1: failing checks per defect
d=[("DEF-04 Rule order (Minor)",6),("DEF-06 Drop window, cross-year (Major)",6),("DEF-02 Touching = clash (Major)",5),("DEF-01 First prerequisite only (Major)",4),("DEF-07 Credit limit off by one (Major)",4),("DEF-03 Refusal takes a seat (Critical)",3),("DEF-05 Generic refusal text (Major)",3),("DEF-08 C+ can repeat (Major)",2)]
fig,ax=plt.subplots(figsize=(7.2,2.9),dpi=200)
y=range(len(d))[::-1]
ax.barh(list(y),[v for _,v in d],color=B,height=0.62)
ax.set_yticks(list(y)); ax.set_yticklabels([n for n,_ in d])
for yy,(n,v) in zip(y,d): ax.text(v+0.1,yy,str(v),va="center",fontsize=9)
ax.set_xlim(0,7.2); ax.set_xlabel("Failing checks traced to the defect (33 in total)")
for s in ("top","right"): ax.spines[s].set_visible(False)
ax.xaxis.grid(True,color="#efefef"); ax.set_axisbelow(True)
plt.tight_layout(); plt.savefig(O+"fig1_failures_per_defect.png"); plt.close()
# Fig 2: own vs AI (R2 + R4)
fig,axs=plt.subplots(1,3,figsize=(7.2,2.4),dpi=200)
panels=[("Test runs",43,122,""),("Defects found (of 4)",4,3,""),("Redundant runs",14,50,"%")]
for ax,(t,a,b,u) in zip(axs,panels):
    ax.bar([0,1],[a,b],color=[B,OR],width=0.6)
    for x,v in ((0,a),(1,b)): ax.text(x,v+max(a,b)*0.03,f"{v}{u}",ha="center",fontsize=10)
    ax.set_xticks([0,1]); ax.set_xticklabels(["Designed","AI"]); ax.set_title(t,fontsize=9,color="#191919")
    ax.set_ylim(0,max(a,b)*1.2); ax.set_yticks([])
    for s in ("top","right","left"): ax.spines[s].set_visible(False)
plt.tight_layout(); plt.savefig(O+"fig2_designed_vs_ai.png"); plt.close()

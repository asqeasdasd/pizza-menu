"""Build the mod's code-defined pixel glyphs in its established gold/cream palette."""
from pathlib import Path
from PIL import Image, ImageDraw
ROOT=Path(__file__).resolve().parents[2]/'src/main/resources/assets/pizzamenu/textures/items/icons'
ROOT.mkdir(parents=True,exist_ok=True)
# Five-column bitmap glyphs; no operating-system fonts or raster reference edits.
FONT={
'0':[14,17,19,21,25,17,14],'1':[4,12,4,4,4,4,14],'2':[14,17,1,2,4,8,31],'3':[30,1,1,14,1,1,30],'4':[2,6,10,18,31,2,2],'5':[31,16,16,30,1,1,30],'6':[14,16,16,30,17,17,14],'7':[31,1,2,4,8,8,8],'8':[14,17,17,14,17,17,14],'9':[14,17,17,15,1,1,14],
'A':[14,17,17,31,17,17,17],'B':[30,17,17,30,17,17,30],'C':[15,16,16,16,16,16,15],'D':[30,17,17,17,17,17,30],'E':[31,16,16,30,16,16,31],'F':[31,16,16,30,16,16,16],'G':[15,16,16,23,17,17,15],'H':[17,17,17,31,17,17,17],'I':[14,4,4,4,4,4,14],'J':[7,2,2,2,18,18,12],'K':[17,18,20,24,20,18,17],'L':[16,16,16,16,16,16,31],'M':[17,27,21,21,17,17,17],'N':[17,25,21,19,17,17,17],'O':[14,17,17,17,17,17,14],'P':[30,17,17,30,16,16,16],'Q':[14,17,17,17,21,18,13],'R':[30,17,17,30,20,18,17],'S':[15,16,16,14,1,1,30],'T':[31,4,4,4,4,4,4],'U':[17,17,17,17,17,17,14],'V':[17,17,17,17,17,10,4],'W':[17,17,17,21,21,27,17],'X':[17,17,10,4,10,17,17],'Y':[17,17,10,4,4,4,4],'Z':[31,1,2,4,8,16,31]}
SYMBOLS=['plus','minus','multiply','divide','equals','arrow_left','arrow_right','arrow_up','arrow_down','check','cross','heart','star','warning','info','home','clock','gear','lock','key','shield','sword','skull','coin','book','bolt','flame','water']
def make(key):
 image=Image.new('RGBA',(16,16));d=ImageDraw.Draw(image)
 d.rectangle((2,0,13,15),fill='#17130e');d.rectangle((0,2,15,13),fill='#17130e');d.rectangle((1,2,14,13),fill='#9a7437');d.rectangle((2,1,13,14),fill='#9a7437');d.rectangle((2,2,13,13),fill='#30271b');d.line((3,2,12,2),fill='#d7b76d');d.line((2,3,2,11),fill='#b4914c');d.line((3,13,12,13),fill='#624c29')
 c='#f1dcaa';line=lambda points,width=1:d.line(points,fill=c,width=width)
 if len(key)==1:
  for y,row in enumerate(FONT[key]):
   for x in range(5):
    if row&(1<<(4-x)):d.point((5+x,4+y),fill=c)
 elif key=='plus':line((4,7,11,7),2);line((7,4,7,11),2)
 elif key=='minus':line((4,7,11,7),2)
 elif key in ['multiply','cross']:line((4,4,11,11),2);line((11,4,4,11),2)
 elif key=='divide':line((4,7,11,7));d.rectangle((7,4,8,5),fill=c);d.rectangle((7,10,8,11),fill=c)
 elif key=='equals':line((4,6,11,6));line((4,9,11,9))
 elif key.startswith('arrow_'):
  if key.endswith('right'):line((4,7,11,7),2);line((8,4,11,7,8,10),2)
  elif key.endswith('left'):line((11,7,4,7),2);line((7,4,4,7,7,10),2)
  elif key.endswith('up'):line((7,11,7,4),2);line((4,7,7,4,10,7),2)
  else:line((7,4,7,11),2);line((4,8,7,11,10,8),2)
 elif key=='check':line((3,7,6,10,12,4),2)
 elif key=='heart':d.polygon([(3,5),(4,4),(6,4),(8,6),(10,4),(12,5),(12,8),(8,12),(3,8)],fill='#cb806d')
 elif key=='star':d.polygon([(8,3),(9,6),(12,6),(10,8),(11,12),(8,10),(4,12),(5,8),(3,6),(6,6)],fill=c)
 elif key=='warning':line((8,3,13,12,2,12,8,3));line((8,6,8,8));d.point((8,10),fill=c)
 elif key=='info':d.rectangle((7,4,8,5),fill=c);line((6,7,8,7,8,11,10,11));line((6,11,10,11))
 elif key=='home':line((3,7,8,3,12,7));line((4,7,4,12,11,12,11,7));d.rectangle((7,9,8,12),fill=c)
 elif key=='clock':d.ellipse((3,3,12,12),outline=c);line((7,5,7,8,10,8))
 elif key=='gear':d.ellipse((4,4,11,11),outline=c);d.ellipse((6,6,9,9),outline=c);line((7,2,8,4),2);line((7,11,8,13),2);line((2,7,4,8),2);line((11,7,13,8),2)
 elif key=='lock':d.rectangle((4,7,11,12),outline=c);line((5,7,5,4,10,4,10,7));line((7,9,7,10))
 elif key=='key':d.ellipse((3,3,8,8),outline=c);line((7,7,12,12));line((10,10,12,8));line((11,11,13,9))
 elif key=='shield':line((3,4,12,4,12,8,8,12,3,8,3,4));line((7,5,7,10))
 elif key=='sword':d.polygon([(10,3),(12,3),(12,5),(6,11),(4,9)],fill=c);line((3,8,7,12));line((3,12,5,10),2)
 elif key in ['skull','head']:d.rectangle((4,4,11,10),fill=c);d.rectangle((5,10,10,12),fill=c);d.rectangle((5,6,6,7),fill='#30271b');d.rectangle((9,6,10,7),fill='#30271b');line((6,11,9,11))
 elif key=='coin':d.ellipse((4,3,11,12),outline=c);line((7,4,7,11));line((6,5,9,5));line((6,9,9,9))
 elif key=='book':line((2,4,6,4,8,6,10,4,13,4,13,12,9,12,8,13,6,12,2,12,2,4));line((8,6,8,12))
 elif key=='bolt':d.polygon([(8,3),(4,8),(7,8),(6,12),(12,6),(9,6),(11,3)],fill=c)
 elif key=='flame':d.polygon([(8,2),(11,7),(12,9),(10,12),(5,12),(3,9),(5,5),(5,8),(7,6)],fill='#d39b52')
 elif key=='water':d.polygon([(8,3),(12,9),(11,12),(5,12),(3,9)],fill='#83b8c4');line((5,9,6,11))
 return image

# Preserve the original 64 metadata IDs. New reference glyphs are appended.
EXTRA='currency_red currency_gold currency_green underscore dot comma exclamation question colon semicolon slash backslash quote apostrophe ampersand caret hash percent less less_equal greater greater_equal tilde brackets_left brackets_right brace_left brace_right paren_left paren_right color_red color_green color_blue color_cyan color_purple color_yellow color_white color_gray color_black forbidden heart_outline corner_tl corner_tr corner_bl corner_br tee_left tee_right tee_up tee_down crosshair circle circle_filled diagonal_ne diagonal_nw diagonal_se diagonal_sw arrow_ne arrow_nw arrow_se arrow_sw double_horizontal double_vertical shuffle_horizontal shuffle_vertical swap_horizontal rotate_ccw rotate_cw enter_left enter_right battery_low battery_full battery_empty radiation thermometer_cold thermometer_hot thermometer_normal thermometer_freeze thermometer_max download upload crown firework potions anchor flask sun moon snow rain cloud waves flag flag_white unlock target ghost radar eye hourglass timer_stopwatch refresh loop power volume mute music infinity cube portal rocket planet leaf pickaxe wrench trash copy paste keyboard calculator stack64 not_equal at backtick'.split()

def extra(key):
 image=make('');d=ImageDraw.Draw(image);c='#f4dfa6';dark='#30271b'
 def line(p,w=1,col=c):d.line(p,fill=col,width=w)
 def rect(p,fill=None):d.rectangle(p,fill=fill,outline=c if fill is None else None)
 def circle(p=(3,3,12,12),fill=None):d.ellipse(p,fill=fill,outline=c if fill is None else None)
 punctuation={'underscore':[0,0,0,0,0,0,31],'dot':[0,0,0,0,0,12,12],'comma':[0,0,0,0,6,6,4],'exclamation':[4,4,4,4,4,0,4],'question':[14,17,1,2,4,0,4],'colon':[0,12,12,0,12,12,0],'semicolon':[0,12,12,0,12,12,8],'slash':[1,2,2,4,8,8,16],'backslash':[16,8,8,4,2,2,1],'quote':[10,10,10,0,0,0,0],'apostrophe':[4,4,8,0,0,0,0],'ampersand':[12,18,20,8,21,18,13],'caret':[4,10,17,0,0,0,0],'hash':[10,31,10,10,31,10,0],'percent':[25,26,2,4,8,11,19],'less':[1,2,4,8,4,2,1],'greater':[16,8,4,2,4,8,16],'less_equal':[2,4,8,4,2,0,31],'greater_equal':[8,4,2,4,8,0,31],'tilde':[0,0,9,22,0,0,0],'brackets_left':[14,8,8,8,8,8,14],'brackets_right':[14,2,2,2,2,2,14],'brace_left':[6,8,8,16,8,8,6],'brace_right':[12,2,2,1,2,2,12],'paren_left':[2,4,8,8,8,4,2],'paren_right':[8,4,2,2,2,4,8]}
 if key=='not_equal':line((4,6,11,6));line((4,9,11,9));line((10,3,5,12))
 elif key=='at':line((11,11,4,11,3,9,3,5,5,3,10,3,12,5,12,9,8,9,8,5,5,5,5,9,8,9))
 elif key=='backtick':line((6,3,8,5),2)
 elif key in punctuation:
  for y,row in enumerate(punctuation[key]):
   for x in range(5):
    if row&(1<<(4-x)):d.point((5+x,4+y),fill=c)
 elif key.startswith('color_'):
  colors=dict(red='#d65354',green='#6cac5d',blue='#497cbd',cyan='#57c5d0',purple='#b069c3',yellow='#d7c758',white='#eee7d9',gray='#8d9296',black='#383b40');rect((3,3,12,12),colors[key[6:]]);line((4,3,11,3),col='#ffffff');line((3,4,3,10),col='#ddd7c2')
 elif key.startswith('currency_'):
  col={'red':'#c76a62','gold':'#d6b44f','green':'#78b65c'}[key[9:]];circle(fill=col);line((10,5,6,5,5,7,5,10,10,10));line((3,7,10,7));line((3,9,9,9))
 elif key in ['forbidden','heart_outline']:
  if key=='forbidden':circle();line((4,11,11,4),2,col='#cf776a')
  else:line((3,5,5,4,8,6,10,4,12,5,12,8,8,12,3,8,3,5),col='#df9b88')
 elif key.startswith('corner_'):
  x=4 if key.endswith(('tl','bl')) else 11;y=4 if key.endswith(('tl','tr')) else 11;line((x,11 if y==4 else 4,x,y,11 if x==4 else 4,y),2)
 elif key.startswith('tee_') or key=='crosshair':
  if key in ['crosshair','tee_up','tee_down']:line((3,8,12,8),2)
  if key in ['crosshair','tee_left','tee_right']:line((8,3,8,12),2)
  if key=='tee_up':line((8,3,8,8),2)
  if key=='tee_down':line((8,8,8,12),2)
  if key=='tee_left':line((3,8,8,8),2)
  if key=='tee_right':line((8,8,12,8),2)
 elif key in ['circle','circle_filled']:circle(fill=c if key.endswith('filled') else None)
 elif key.startswith(('arrow_','diagonal_')):
  direction=key.split('_')[-1];x=12 if 'e' in direction else 3;y=3 if 'n' in direction else 12;line((15-x,15-y,x,y),2)
  if key.startswith('arrow_'):line((x,15-y,x,y,15-x,y),2)
 elif key in ['double_horizontal','swap_horizontal','shuffle_horizontal','double_vertical','shuffle_vertical']:
  if 'vertical' in key:line((5,12,5,3,3,5));line((10,3,10,12,12,10))
  else:line((3,5,12,5,10,3));line((12,10,3,10,5,12))
  if 'shuffle' in key:line((5,5,10,10))
 elif key in ['rotate_ccw','rotate_cw','refresh','loop']:
  d.arc((3,3,12,12),30,325,fill=c,width=1);line((3,3,3,7,7,7) if key in ['rotate_ccw','loop'] else (8,3,12,3,12,7))
  if key=='loop':line((8,11,12,11,12,7))
 elif key.startswith('enter_'):
  line((11,3,11,8,3,8,6,5));line((3,8,6,11))
  if key.endswith('right'):image=image.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
 elif key.startswith('battery_'):
  rect((4,4,11,12));rect((6,2,9,3),c);level={'low':10,'full':5,'empty':12}[key[8:]]
  if level<12:rect((6,level,9,10),'#9cbe73')
 elif key=='radiation':
  circle();d.pieslice((4,4,11,11),20,80,fill=c);d.pieslice((4,4,11,11),140,200,fill=c);d.pieslice((4,4,11,11),260,320,fill=c);circle((6,6,9,9),dark);circle((7,7,8,8),c)
 elif key.startswith('thermometer_'):
  line((6,9,6,3,9,3,9,9));circle((5,8,10,13));color='#91cad6' if key.endswith(('cold','freeze')) else '#df8369';line((7,5 if key.endswith(('hot','max')) else 8,7,11),2,color);line((11,4,12,4));line((11,6,12,6))
 elif key in ['download','upload']:
  line((3,10,3,12,12,12,12,10));line((7,3,7,9),2);line((4,6,7,9,10,6) if key=='download' else (4,6,7,3,10,6),2)
 elif key=='crown':line((3,5,5,8,8,4,10,8,13,5,11,12,4,12,3,5));line((5,10,11,10))
 elif key in ['potions','flask']:
  line((6,3,9,3,9,6,12,10,11,12,4,12,3,10,6,6,6,3));rect((5,9,10,11),'#bd879c');line((6,2,9,2),2)
 elif key=='anchor':circle((6,2,9,5));line((8,5,8,12,4,10,3,7));line((8,12,11,10,12,7));line((5,6,10,6))
 elif key=='sun':circle((5,5,10,10),'#d9b65c');line((7,2,7,3));line((7,12,7,13));line((2,7,3,7));line((12,7,13,7));line((3,3,4,4));line((11,11,12,12));line((11,4,12,3));line((3,12,4,11))
 elif key=='moon':circle(fill=c);circle((7,2,14,10),dark)
 elif key=='snow':line((7,3,7,12));line((3,5,12,10));line((3,10,12,5));line((5,3,7,5,9,3));line((5,12,7,10,9,12))
 elif key in ['cloud','rain','waves']:
  if key=='waves':line((3,5,5,4,7,6,9,4,12,5));line((3,9,5,8,7,10,9,8,12,9));line((3,12,12,12))
  else:line((3,9,2,7,4,5,6,5,7,3,10,3,11,5,13,6,13,9,3,9));
  if key=='rain':line((5,11,4,13),col='#89bfcd');line((9,11,8,13),col='#89bfcd')
 elif key in ['flag','flag_white']:line((4,13,4,3,12,3,10,6,12,8,4,8));rect((5,4,9,7),'#d28d73' if key=='flag' else c)
 elif key=='unlock':rect((4,7,11,12));line((8,7,8,3,12,3,12,6));line((7,9,7,10))
 elif key in ['target','radar','eye']:
  if key=='eye':line((2,8,5,5,10,5,13,8,10,11,5,11,2,8));circle((6,6,9,9),c)
  else:circle();circle((5,5,10,10));d.point((8,8),fill=c);line((8,8,12,4)) if key=='radar' else None
 elif key=='ghost':line((4,12,4,5,6,3,9,3,11,5,11,12,9,10,7,12,5,10,4,12));rect((6,6,6,7),c);rect((9,6,9,7),c)
 elif key in ['hourglass','timer_stopwatch']:
  if key=='hourglass':line((4,3,11,3,11,5,5,10,5,12,11,12,11,10,5,5,5,3));line((7,9,9,11))
  else:circle((3,5,12,13));line((7,7,7,10,10,10));line((6,3,9,3),2)
 elif key=='power':d.arc((3,3,12,12),-60,240,fill=c);line((7,2,7,8),2)
 elif key in ['volume','mute','music']:
  if key=='music':line((6,11,6,4,11,3,11,10));circle((3,10,6,12),c);circle((8,9,11,11),c)
  else:line((3,6,5,6,8,3,8,12,5,9,3,9,3,6));line((10,5,12,7,10,10) if key=='volume' else (10,5,13,10));line((13,5,10,10)) if key=='mute' else None
 elif key=='infinity':line((2,8,4,5,6,5,10,11,12,11,14,8,12,5,10,5,6,11,4,11,2,8))
 elif key in ['cube','planet','portal']:
  line((3,5,8,2,12,5,12,11,8,14,3,11,3,5,8,8,12,5));line((8,8,8,14));
  if key=='portal':circle((5,5,10,10),'#b690c9')
  if key=='planet':line((2,11,12,4),col='#89b8ba')
 elif key=='rocket':line((5,11,5,6,8,2,10,6,10,11,5,11));circle((7,6,8,7));line((5,8,3,12,5,11));line((10,8,12,12,10,11));line((7,12,7,14),2,col='#db9b56')
 elif key=='leaf':line((3,12,5,5,12,3,11,10,3,12,9,6));line((5,8,8,8),col='#9dc081')
 elif key in ['pickaxe','wrench']:
  line((4,12,10,4),2)
  if key=='pickaxe':line((4,4,8,3,12,5,12,8),2)
  else:line((7,3,7,6,10,8,13,5,10,5,10,2))
 elif key=='trash':rect((4,5,11,12));line((3,4,12,4));line((6,2,9,2));line((6,7,6,10));line((9,7,9,10))
 elif key in ['copy','paste']:
  rect((3,3,9,10));rect((6,6,12,13),dark);rect((6,6,12,13));line((8,8,10,8));line((8,10,10,10))
  if key=='paste':rect((4,2,8,4),c)
 elif key=='keyboard':
  rect((2,5,13,12))
  for y in [7,9]:
   for x in [4,6,8,10,12]:d.point((x,y),fill=c)
  line((5,11,10,11));line((7,4,7,2,10,2))
 elif key=='calculator':
  rect((4,2,11,13));rect((5,3,10,5),'#89b4ae')
  for y in [7,9,11]:
   for x in [5,7,9]:d.point((x,y),fill=c)
 elif key=='stack64':
  rect((3,3,12,12));line((5,5,4,5,4,9,6,9,6,7,4,7));line((8,5,8,7,11,7));line((10,5,10,9))
 elif key=='firework':line((7,6,7,12));line((3,3,5,5));line((10,5,12,3));line((2,8,4,8));line((11,8,13,8));circle((6,4,8,6),'#d6aa63')
 return image

KEYS=list(FONT)+SYMBOLS+EXTRA
assert len(KEYS)==len(set(KEYS))
for key in KEYS+['head']:
 image=(make(key) if key in FONT or key in SYMBOLS or key=='head' else extra(key)).resize((32,32),Image.Resampling.NEAREST)
 # Crisp metal edge, shadowed glyph and warm specular pixel corners.
 d=ImageDraw.Draw(image);d.line((5,3,26,3),fill='#f6d894');d.line((3,5,3,25),fill='#cfa354');d.line((5,28,26,28),fill='#48371f');d.point((5,5),fill='#fff1c4');d.point((26,5),fill='#fff1c4')
 image.save(ROOT/(key+'.png'))
java=Path(__file__).resolve().parents[2]/'src/main/java/ru/pizzamenu/item/DecorativeItems.java'
import re
text=java.read_text();text=re.sub(r'public static final String\[\] KEYS=.*?\.split\(" "\);','public static final String[] KEYS=("'+' '.join(KEYS)+'").split(" ");',text);java.write_text(text)
print('Built',len(KEYS),'improved glyph textures plus legacy head fallback')


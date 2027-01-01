"""Optional CPU Skia smoke test. Run from the repo root with skia-python."""
from pathlib import Path
import skia

source = Path('moglass-optics/src/main/kotlin/Optics.kt').read_text().split('"""')[1]
effect = skia.RuntimeEffect.MakeForShader(source)
scene = skia.GradientShader.MakeLinear([(0, 0), (160, 0)], [skia.ColorBLACK, skia.ColorWHITE])

def render(join, radius=30, zoom=1.1):
    builder = skia.RuntimeShaderBuilder(effect)
    builder.setChild('scene', scene)
    for k, v in dict(extent=[160,100],finger=[0,0],a=[45,50],b=[115,50],
                     optics=[10,1,zoom,12],finish=[0,.7,.3,1],shape=[50,0,radius,join],
                     mode=[1,0]).items():
        builder.setUniform(k, list(map(float, v)))
    surface = skia.Surface(160,100)
    surface.getCanvas().drawPaint(skia.Paint(Shader=builder.makeShader()))
    return surface.makeImageSnapshot().toarray()

separate = render(0)
joined = render(40)
assert separate[50,80,3] == 0
assert joined[50,80,3] == 255
assert joined[0,0,3] == 0
assert joined[50,45,3] == joined[50,115,3] == 255
assert render(0,0,1.5)[50,105,0] < render(0,0,1.0)[50,105,0]
print('Skia', skia.__version__, 'OK: separation, fusion, corners, centers, zoom')

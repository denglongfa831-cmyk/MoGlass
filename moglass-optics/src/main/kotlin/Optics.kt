package com.moqiu.moglass.optics

import android.graphics.RuntimeShader
import android.graphics.RenderEffect
import androidx.compose.ui.geometry.Offset
import com.moqiu.moglass.core.GlassStyle

// The implicit surface supplies both coverage and a finite-difference optical normal.
private const val SOURCE = """
uniform shader scene;
uniform float2 extent, finger, a, b;
uniform float4 optics, finish, shape;
uniform float2 mode;
float field(float2 p) {
    float2 h = extent * .5;
    if (shape.z > 0.) {
        float u = length(p-a)-shape.z;
        float v = length(p-b)-shape.z;
        float k = max(.01,shape.w);
        float t = max(k-abs(u-v),0.)/k;
        return min(u,v)-.25*k*t*t;
    }
    float r = min(shape.x,min(h.x,h.y));
    float2 q = abs(p-h)-h+r;
    float2 s = max(q,0.);
    float e = mix(2.55,2.,smoothstep(.72,1.,r/min(h.x,h.y)));
    return min(max(q.x,q.y),0.)+pow(pow(s.x,e)+pow(s.y,e),1./e)-r;
}
float3 rgb(float2 p) { return scene.eval(clamp(p,float2(.5),extent-.5)).rgb; }
half4 main(float2 p) {
    float d = field(p);
    float alpha = 1.-smoothstep(-1.,.2,d);
    if (d > .2) return half4(0.);
    float2 n = float2(field(p+float2(1,0))-field(p-float2(1,0)),
                      field(p+float2(0,1))-field(p-float2(0,1)));
    n /= max(.001,length(n));
    float rim = 1.-smoothstep(0.,max(1.,optics.w),-d);
    float2 c = extent*.5;
    if(shape.z>0.) c=mix(a,b,smoothstep(-max(shape.w,1.),max(shape.w,1.),length(p-a)-length(p-b)));
    float2 uv = c+(p-c)/optics.z-n*optics.x*rim*rim;
    float2 split = n*optics.y*rim;
    float3 col = rgb(uv);
    if (rim>.001 && optics.y>0.) col=float3(rgb(uv+split).r,col.g,rgb(uv-split).b);
    if(shape.y>0.) {
        float r = shape.y*smoothstep(0.,1.,p.y/extent.y);
        col = .25*col+.125*(rgb(uv+float2(r,0))+rgb(uv-float2(r,0))+rgb(uv+float2(0,r))+rgb(uv-float2(0,r)))
            +.0625*(rgb(uv+r)+rgb(uv-r)+rgb(uv+float2(r,-r))+rgb(uv+float2(-r,r)));
    }
    float l = dot(col,float3(.2126,.7152,.0722));
    col = mix(col,float3(mode.x),finish.x*(.7+.3*abs(mode.x-l)));
    float light = dot(n,float2(-.58,-.815));
    float line = 1.-smoothstep(0.,finish.w*1.45,-d);
    float glint = exp(-length(p-finger)/(finish.w*42.))*mode.y;
    col *= 1.-finish.z*rim*(.5-.36*light);
    col += finish.y*(line*(.25+.72*pow(abs(light),4.))+.16*rim*max(0.,light)+glint*(.28+rim));
    return half4(clamp(col,0.,1.)*alpha,alpha);
}
"""
class Optics {
    private val shader = RuntimeShader(SOURCE)
    fun apply(style: GlassStyle, density: Float, w: Float, h: Float, dark: Boolean,
              finger: Offset, press: Float, first: Offset, second: Offset, radius: Float): RenderEffect {
        with(shader) {
            setFloatUniform("extent",w,h)
            setFloatUniform("finger",finger.x,finger.y)
            setFloatUniform("a",first.x,first.y)
            setFloatUniform("b",second.x,second.y)
            setFloatUniform("optics",style.bend*density,style.dispersion*density,style.zoom,style.thickness*density)
            setFloatUniform("finish",style.tint,style.shine,style.shadow,density)
            setFloatUniform("shape",style.corner*density,if(style.progressive) style.blur*density else 0f,radius,style.join*density)
            setFloatUniform("mode",if(dark) .035f else 1f,press)
        }
        return RenderEffect.createRuntimeShaderEffect(shader,"scene")
    }
}

#version 120

uniform sampler2D colortex0;
uniform sampler2D colortex1;
varying vec2 texcoord;
void main() {
	vec4 scene = texture2D(colortex0, texcoord);

	gl_FragData[0] = vec4(texture2D(colortex1, texcoord).rgb + scene.rgb * 0.0, 1.0);
}

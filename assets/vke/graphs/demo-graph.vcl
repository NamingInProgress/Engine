<render-graph name="demo">
    <passes>
        <render-pass name="main" parent="vke:scene">
            <outputs>
                <texture name="colorOut"/>
                <texture name="depthOut" type="depth_stencil" format="DEPTH32F_STENCIL8"/>
            </outputs>
        </render-pass>

        <render-pass name="debug" parent="debug">
            <outputs>
                <texture name="colorOut" source="main.colorOut"/>
                <texture name="depthOut" type="depth_stencil" format="DEPTH32F_STENCIL8" source="main.depthOut"/>
            </outputs>
        </render-pass>

        <render-pass name="skybox" parent="vke:skybox">
            <outputs>
                <texture name="colorOut" source="debug.colorOut"/>
                <texture name="depthOut" type="depth_stencil" format="DEPTH32F_STENCIL8" source="debug.depthOut"/>
            </outputs>
        </render-pass>

        <render-pass name="ssr" parent="ssr">
            <inputs>
                <input name="colorIn" source="skybox.colorOut"/>
                <input name="normalIn" source="main.gbuf_normal"/>
                <input name="depthIn" source="skybox.depthOut"/>
            </inputs>
            <outputs>
                <texture name="colorOut"/>
            </outputs>
        </render-pass>

        <render-pass name="post" parent="vke:post">
            <inputs>
                <input name="colorIn" source="ssr.colorOut"/>
                <input name="depthIn" source="skybox.depthOut"/>
                <input name="normalIn" source="main.gbuf_normal"/>
            </inputs>
            <data>
                <stages>
                    <stage name="bloom"/>
<!--                    <stage name="normal-render"/>-->
                </stages>
            </data>
        </render-pass>

        <image-to-screen source="post.colorOut"/>
    </passes>
</render-graph>
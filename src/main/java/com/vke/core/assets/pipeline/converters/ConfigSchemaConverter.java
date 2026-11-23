package com.vke.core.assets.pipeline.converters;

import com.vke.api.assets.Protocols;
import com.vke.api.assets.anot.Converter;
import com.vke.api.parsing.xml.ConfigDocument;
import com.vke.api.parsing.xml.schema.ConfigSchema;
import com.vke.core.Context;
import com.vke.core.assets.AssetException;
import com.vke.core.assets.pipeline.StageElement;
import com.vke.core.assets.pipeline.apis.AssetConverter;
import com.vke.core.assets.pipeline.apis.AssetData;

@Converter
public class ConfigSchemaConverter implements AssetConverter {
    @Override
    public String from() {
        return Protocols.CONFIG;
    }

    @Override
    public String to() {
        return Protocols.SCHEMA;
    }

    @Override
    public AssetData performConversion(Context context, StageElement input, ConfigArrayNode arguments) throws AssetException {
        ConfigDocument doc = input.getAssetData().getDataAs();
        try {
            ConfigSchema schema = ConfigSchema.readVke(doc, input.getAssetName().upgrade());
            return new AssetData(Protocols.SCHEMA, schema);
        } catch (ConfigParser.ConfigParseException e) {
            throw new RuntimeException(e);
        }
    }
}

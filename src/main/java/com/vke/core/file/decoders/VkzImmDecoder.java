package com.vke.core.file.decoders;

import com.vke.api.file.DecodeException;
import com.vke.api.file.Decoder;
import com.vke.api.vkz.ArchiveType;
import com.vke.api.vkz.VkzArchive;
import com.vke.core.Context;
import com.vke.core.services2.Services;
import com.vke.core.vkz.service.Vkz;

import java.io.InputStream;

public class VkzImmDecoder implements Decoder<VkzArchive> {
    public static final String KEY = "vkz-imm";

    @Override
    public VkzArchive decode(Context context, InputStream input) throws DecodeException {
        Vkz vkz = context.service(Services.VKZ);
        return vkz.open(input, ArchiveType.InflateAll);
    }
}

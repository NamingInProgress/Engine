package com.vke.core.file.ogg.vorbis;

import com.vke.core.audio.pcm.PCMInfo;
import com.vke.core.file.io.bit.BitOrdering;
import com.vke.core.file.io.bit.BitStreamUtils;
import com.vke.core.file.io.bit.input.BitInputStream;
import com.vke.core.file.io.bit.input.FastBitInputStream;
import com.vke.core.file.ogg.OggPacketReader;
import com.vke.core.file.ogg.vorbis.data.VorbisAudioPacketDecoder;
import com.vke.core.file.ogg.vorbis.header.CommentHeader;
import com.vke.core.file.ogg.vorbis.header.IdentHeader;
import com.vke.core.file.ogg.vorbis.header.VorbisHeaderPacketHeader;
import com.vke.core.file.ogg.vorbis.header.VorbisPCMInfoExtension;
import com.vke.core.file.ogg.vorbis.header.setup.SetupHeader;
import com.vke.core.file.utils.DataUtils;
import com.vke.utils.Utils;
import com.vke.utils.io.SeekableInputStream;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class VorbisDecoder {
    public static final int[] VORBIS_MAGIC = {0x76, 0x6f, 0x72, 0x62, 0x69, 0x73};

    private final OggPacketReader oggDecoder;

    private SeekableInputStream originalStream;
    private InputStream stream;
    private BitInputStream bitStream;

    private VorbisPCMInfoExtension info;
    private VorbisAudioPacketDecoder audioPacketDecoder;

    private final Object seekingLock = new Object();

    public VorbisDecoder(SeekableInputStream stream) {
        this.originalStream = stream;
        this.oggDecoder = new OggPacketReader(stream);
    }

    public PCMInfo decodeMeta() throws IOException {
        IdentHeader ident = null;
        CommentHeader comment = null;
        SetupHeader setup = null;

        for (int i = 0; i < 3; i++) {
            VorbisHeaderPacketHeader h = startHeaderPacket();

            if (h.isIdent()) ident = new IdentHeader(bitStream);
            else if (h.isComment()) comment = new CommentHeader(bitStream);
            else if (h.isSetup() && ident != null) setup = new SetupHeader(ident, bitStream);
            else throw new VorbisStreamUndecodableException();
        }

        if (Utils.anyNull(ident, comment, setup)) {
            throw new VorbisStreamUndecodableException();
        }

        //to make intellij happy :)
        assert ident != null && comment != null && setup != null;

        bitStream.alignToByte();

        this.info = new VorbisPCMInfoExtension(ident, comment, setup);
        this.audioPacketDecoder = new VorbisAudioPacketDecoder(info);
        return new PCMInfo((int) ident.sampleRate, ident.channels, 32, -1, info);
    }

    //false if ogg is done
    private boolean setupPacket(boolean isHeader) throws IOException {
        byte[] packet = oggDecoder.readNextPacket(!isHeader);
        if (packet == null) {
            return false;
        }
        this.stream = new ByteArrayInputStream(packet);
        this.bitStream = new FastBitInputStream(stream);
        this.bitStream.setOrdering(BitOrdering.LSB_FIRST);
        return true;
    }

    private VorbisHeaderPacketHeader startHeaderPacket() throws IOException {
        if (!setupPacket(true)) {
            throw new VorbisStreamUndecodableException("Stream ended while reading the header.");
        }

        int type = DataUtils.readU8(stream);
        int[] V_O_R_B_I_S = DataUtils.readU8N(6, stream);
        if (!Arrays.equals(V_O_R_B_I_S, VORBIS_MAGIC)) {
            throw new IOException("Not a vorbis packet!");
        }
        return new VorbisHeaderPacketHeader(type);
    }

    public float[/*frame*/][/*channel*/] decodeAudioPacket() throws IOException {
        synchronized (seekingLock) {
            while (setupPacket(false)) {
                boolean isHeaderPacket = BitStreamUtils.readFlag(bitStream);
                if (!isHeaderPacket) {
                    return audioPacketDecoder.decodeAudioPacket(bitStream);
                }
            }
            return null;
        }
    }

    public void seek(long granuleAkaFrame) throws IOException {
        synchronized (seekingLock) {
            oggDecoder.seekTo(granuleAkaFrame);
            audioPacketDecoder.reset();
        }
    }
}

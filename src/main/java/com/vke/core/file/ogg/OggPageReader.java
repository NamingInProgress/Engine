package com.vke.core.file.ogg;

import com.carrotsearch.hppc.LongStack;
import com.vke.core.file.deflate.decompress.BitUtils;
import com.vke.core.file.utils.Ascii4;
import com.vke.core.file.utils.DataUtils;
import com.vke.utils.io.SeekableInputStream;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

public class OggPageReader {
    public static final Ascii4 MAGIC = new Ascii4('O', 'g', 'g', 'S');

    private final SeekableInputStream stream;
    private final LongStack previousPagesPos;
    private long currentPagePos = -1;
    private PageHeader currentHeader;

    public OggPageReader(SeekableInputStream stream) {
        this.stream = stream;
        this.previousPagesPos = new LongStack();
    }

    public synchronized PageHeader parsePageHeader(boolean pushPosition) throws IOException {
        try {
            if (currentPagePos >= 0 && pushPosition) {
                previousPagesPos.push(currentPagePos);
            }
            currentPagePos = stream.position();
            parseHeader0();
            return currentHeader;
        } catch (EOFException e) {
            return null;
        }
    }

    private void parseHeader0() throws IOException {
        Ascii4 magic = Ascii4.read(stream);
        if (!magic.equals(MAGIC)) {
            throw new IOException("This stream is not an Ogg stream!");
        }
        int oggVersion = DataUtils.readU8(stream);
        int headerFlags = DataUtils.readU8(stream);
        boolean packetContinuation = BitUtils.bitsContains(headerFlags, 0x01);
        boolean bos = BitUtils.bitsContains(headerFlags, 0x02);
        boolean eos = BitUtils.bitsContains(headerFlags, 0x04);
        long granulePos = DataUtils.readU64LittleEndian(stream);
        long serialNum = DataUtils.readU32LittleEndian(stream);
        long pageSeqNum = DataUtils.readU32LittleEndian(stream);
        int crc = DataUtils.readU32LittleEndian(stream);
        int numPageSegments = DataUtils.readU8(stream);
        int[] segmentTable = DataUtils.readU8N(numPageSegments, stream);
        currentHeader = new PageHeader(oggVersion, packetContinuation, bos, eos, granulePos, serialNum, pageSeqNum, crc, segmentTable);
    }

    public synchronized PageHeader getCurrentHeader() {
        return currentHeader;
    }

    public synchronized void revokePage() throws IOException {
        if (!previousPagesPos.isEmpty()) {
            long pos = previousPagesPos.pop();
            stream.seek(pos);
            currentPagePos = stream.position();
            parseHeader0();
        }
    }

    public synchronized void advancePage() throws IOException {
        int sum = 0;
        for (int seg : currentHeader.segmentTable) {
            sum += seg + 1;
        }
        long newPosition = currentPagePos + 27 + sum;
        stream.seek(newPosition);
        parsePageHeader(true);
    }

    public synchronized void searchForGranule(long granule) throws IOException {
        if (currentHeader == null) {
            parsePageHeader(true);
        }
        if (currentHeader.granulePos == granule) {
            revokePage();
            return;
        }
        if (currentHeader.granulePos < granule) {
            while (currentHeader.granulePos < granule) {
                //this throws when out of bounds so no worries
                advancePage();
            }
            revokePage();
            revokePage();
        } else {
            while (currentHeader.granulePos > granule || currentHeader.granulePos == -1) {
                revokePage();
            }
            revokePage();
        }
    }

    public void returnStreamToStartOfPage() throws IOException {
        stream.seek(currentPagePos);
    }

    public record PageHeader(
            int oggVersion,
            boolean packetContinuation,
            boolean bos,
            boolean eos,
            long granulePos,
            long serialNum,
            long pageSeqNum,
            int crc,
            int[] segmentTable
    ) {}
}

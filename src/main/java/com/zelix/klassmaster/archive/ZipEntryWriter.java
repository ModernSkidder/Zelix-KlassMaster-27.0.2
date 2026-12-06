package com.zelix.klassmaster.archive;

import com.zelix.klassmaster.util.ZKMAssert;

import java.io.*;
import java.util.zip.CRC32;
import java.util.zip.CheckedOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ZipEntryWriter {
    public BufferedOutputStream bufferedOutput;
    public ByteArrayOutputStream byteBuffer;
    public int inputLength;
    public InputStream inputStream;
    public ZipOutputStream zipOutputStream;
    public String entryName;
    public boolean compressed;
    public File sourceFile;
    public String sourceKind;

    public ZipEntryWriter(ZipOutputStream zipOutputStream1, String text, boolean compressed, File file1) {
        this.zipOutputStream = zipOutputStream1;
        this.entryName = text;
        this.compressed = compressed;
        this.sourceFile = file1;
        this.sourceKind = "FILE";
    }

    public ZipEntryWriter(ZipOutputStream zipOutputStream1, String text, boolean compressed, InputStream inputStream1,
            int inputLength) {
        this.zipOutputStream = zipOutputStream1;
        this.entryName = text;
        this.compressed = compressed;
        this.inputStream = inputStream1;
        this.inputLength = inputLength;
        this.sourceKind = "IS";
    }

    public ZipEntryWriter(ZipOutputStream zipOutputStream1, String text, boolean compressed) {
        this.zipOutputStream = zipOutputStream1;
        this.entryName = text;
        this.compressed = compressed;
        this.sourceKind = "BAOS";
    }

    public CRC32 writeEntry() throws IOException {
        Object context = null;
        return this.writeEntry((Long) null, (Long) context);
    }

    public CRC32 writeEntry(final Long n, final Long value, final String comment) throws IOException {
        CRC32 crc32 = null;
        final ZipEntry e = new ZipEntry(this.entryName);
        if (n != null) {
            e.setTime(n);
        }
        if (value != null) {
            final Object b = value.toString();
            e.setExtra(((String) b).getBytes("UTF-8"));
            if (comment != null && comment.length() > 0) {
                e.setComment(comment);
            }
        }
        e.setMethod(this.compressed ? 8 : 0);
        if (!this.compressed || this.byteBuffer != null) {
            if (this.sourceFile != null) {
                BufferedInputStream bufferedInputStream = null;
                try {
                    bufferedInputStream = new BufferedInputStream(new FileInputStream(this.sourceFile));
                    final byte[] array = new byte[1024];
                    long size = 0L;
                    crc32 = new CRC32();
                    int value2;
                    int index = value2 = bufferedInputStream.read(array);
                    while (true) {
                        final int len = value2;
                        if (index < 0) {
                            break;
                        }
                        crc32.update(array, 0, len);
                        size += len;
                        index = (value2 = bufferedInputStream.read(array));
                    }
                    bufferedInputStream.close();
                    e.setCrc(crc32.getValue());
                    e.setSize(size);
                    this.zipOutputStream.putNextEntry(e);
                    bufferedInputStream = new BufferedInputStream(new FileInputStream(this.sourceFile));
                    int value3;
                    int index2 = value3 = bufferedInputStream.read(array);
                    while (true) {
                        final int len2 = value3;
                        if (index2 < 0) {
                            break;
                        }
                        this.zipOutputStream.write(array, 0, len2);
                        index2 = (value3 = bufferedInputStream.read(array));
                    }
                    try {
                        bufferedInputStream.close();
                    } catch (final IOException exception) {}
                } finally {
                    if (bufferedInputStream != null) {
                        try {
                            bufferedInputStream.close();
                        } catch (final IOException exception2) {}
                    }
                }
            } else {
                Object b;
                if (this.byteBuffer != null) {
                    this.bufferedOutput.flush();
                    b = this.byteBuffer.toByteArray();
                    this.byteBuffer.close();
                } else {
                    try {
                        b = new byte[this.inputLength];
                        int off = 0;
                        int index3 = 0;
                        int inputLength = this.inputLength;
                        int read;
                        while (index3 < inputLength && (read = this.inputStream.read((byte[]) b, off, Math.min(8192, this.inputLength - off))) != -1) {
                            off = (index3 = off + read);
                            inputLength = this.inputLength;
                        }
                    } finally {
                        if (this.inputStream != null) {
                            try {
                                this.inputStream.close();
                            } catch (final IOException exception3) {}
                        }
                    }
                }
                ZipOutputStream zipOutputStream;
                if (!this.compressed) {
                    crc32 = new CRC32();
                    crc32.update((byte[]) b);
                    e.setCrc(crc32.getValue());
                    e.setSize(((byte[]) b).length);
                    zipOutputStream = this.zipOutputStream;
                } else {
                    zipOutputStream = this.zipOutputStream;
                }
                zipOutputStream.putNextEntry(e);
                this.zipOutputStream.write((byte[]) b, 0, ((byte[]) b).length);
            }
        } else {
            this.zipOutputStream.putNextEntry(e);
            try {
                if (this.inputStream == null) {
                    final File sourceFile = this.sourceFile;
                    final StringBuilder append = new StringBuilder().append("(").append(this.inputStream == null).append(",");
                    ZKMAssert.assertNotNull(sourceFile, ((this.byteBuffer == null) ? append.append(true) : append.append(false)).append(",'").append(this.sourceKind).append("',").append(this.compressed).append(")").toString());
                    this.inputStream = new BufferedInputStream(new FileInputStream(this.sourceFile));
                }
                crc32 = new CRC32();
                final byte[] array2 = new byte[1024];
                InputStream inputStream = this.inputStream;
                int read2;
                while ((read2 = inputStream.read(array2)) >= 0) {
                    this.zipOutputStream.write(array2, 0, read2);
                    crc32.update(array2, 0, read2);
                    inputStream = this.inputStream;
                }
            } finally {
                if (this.inputStream != null) {
                    try {
                        this.inputStream.close();
                    } catch (final IOException exception4) {}
                }
            }
        }
        this.zipOutputStream.flush();
        this.zipOutputStream.closeEntry();
        return crc32;
    }

    public CRC32 writeEntry(Long long1) throws IOException {
        return this.writeEntry(long1, (Long) null);
    }

    public OutputStream getOutputStream() {
        if (this.bufferedOutput == null) {
            this.byteBuffer = new ByteArrayOutputStream();
            CheckedOutputStream checkedOutputStream = new CheckedOutputStream(this.byteBuffer, new CRC32());
            this.bufferedOutput = new BufferedOutputStream(checkedOutputStream);
        }

        this.sourceKind = this.sourceKind + "<";
        return this.bufferedOutput;
    }

    public CRC32 writeEntry(Long long1, Long long2) throws IOException {
        return this.writeEntry(long1, long2, (String) null);
    }
}

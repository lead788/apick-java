package io.github.lead788.apick;

import java.util.Objects;

/** 파일 업로드 값. 요청 값으로 넘기면 파일 파트로 전송됩니다. / A file value sent as a multipart file part. */
public final class ApickFile {
    private final String filename;
    private final String contentType;
    private final byte[] bytes;

    public ApickFile(String filename, String contentType, byte[] bytes) {
        this.filename = Objects.requireNonNull(filename, "filename");
        this.contentType = contentType == null ? "application/octet-stream" : contentType;
        this.bytes = Objects.requireNonNull(bytes, "bytes");
    }

    public String getFilename() {
        return filename;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getBytes() {
        return bytes;
    }
}

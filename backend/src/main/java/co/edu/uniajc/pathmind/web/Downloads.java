package co.edu.uniajc.pathmind.web;

import org.springframework.http.*;

final class Downloads {
    static final MediaType XLSX = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    private Downloads() { }

    static ResponseEntity<byte[]> file(byte[] data, String name, MediaType type) {
        return ResponseEntity.ok().contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(name).build().toString())
                .body(data);
    }
}

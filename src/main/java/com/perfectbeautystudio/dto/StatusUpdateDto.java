package com.perfectbeautystudio.dto;

public class StatusUpdateDto {
    private String status;
    private String note;

    public StatusUpdateDto() {
    }

    public StatusUpdateDto(String status, String note) {
        this.status = status;
        this.note = note;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}

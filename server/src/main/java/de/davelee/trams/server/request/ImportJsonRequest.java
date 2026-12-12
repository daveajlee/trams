package de.davelee.trams.server.request;

import org.springframework.web.multipart.MultipartFile;

public class ImportJsonRequest {

    private MultipartFile file;

    private String company;

    private String numDriversToImport;

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getNumDriversToImport() {
        return numDriversToImport;
    }

    public void setNumDriversToImport(String numDriversToImport) {
        this.numDriversToImport = numDriversToImport;
    }
}

package uae.synergia.delivery_techsys.interfaces;

import java.io.File;

public class ExportCallBack {
    private String error;
    private File file;

    public ExportCallBack(String error, File file) {
        this.error = error;
        this.file = file;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }
}

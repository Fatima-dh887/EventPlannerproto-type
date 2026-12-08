package common;

import entity.Supplier;
import java.io.Serializable;
import java.util.List;

public class Response implements Serializable {

    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;
    private final List<Supplier> suppliers;

    public Response(boolean success, String message,
                    List<Supplier> suppliers) {
        this.success = success;
        this.message = message;
        this.suppliers = suppliers;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<Supplier> getSuppliers() {
        return suppliers;
    }
}
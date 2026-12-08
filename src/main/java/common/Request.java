package common;

import java.io.Serializable;

public class Request implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Type {
        GET_SUPPLIERS,
        UPDATE_SUPPLIER
    }

    private final Type type;
    private final int supplierId;
    private final String phone;
    private final String email;

    public Request(Type type) {
        this(type, 0, null, null);
    }

    public Request(Type type, int supplierId,
                   String phone, String email) {
        this.type = type;
        this.supplierId = supplierId;
        this.phone = phone;
        this.email = email;
    }

    public Type getType() {
        return type;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }
}
package entity;

import java.io.Serializable;

/* Represents a supplier row in the prototype table */
public class Supplier implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String serviceType;
    private String phone;
    private String email;

    public Supplier(int id, String name, String serviceType, String phone, String email) {
        this.id = id;
        this.name = name;
        this.serviceType = serviceType;
        this.phone = phone;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }
}
package vn.tayjava.controller.request;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
@Getter
@Setter
public class AddressRequest implements Serializable {
//    address_type int4 NULL,
//    created_at timestamp(6) NULL,
//    id bigserial NOT NULL,
//    updated_at timestamp(6) NULL,
//    user_id int8 NULL,
//    apartment_number varchar(255) NULL,
//    building varchar(255) NULL,
//    city varchar(255) NULL,
//    country varchar(255) NULL,
//    floor varchar(255) NULL,
//    street varchar(255) NULL,
//    street_number varchar(255) NULL,
    private String apartmentNumber;
    private String floor;
    private String building;
    private String streetNumber;
    private String street;
    private String city;
    private String country;
    private Integer addressType;
}

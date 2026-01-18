package org.jrae.carwashito.web.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ClienteView implements Serializable {

    private static final long serialVersionUID = 1L;


    Long codigoCliente;
    String name;
    String lastName;
    String nickname;
    String password;
    String email;
    String phoneNumber;
    String address;
    String estado;
}
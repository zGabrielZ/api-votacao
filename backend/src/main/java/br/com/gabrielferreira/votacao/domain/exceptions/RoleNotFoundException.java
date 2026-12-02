package br.com.gabrielferreira.votacao.domain.exceptions;

import java.io.Serial;

public class RoleNotFoundException extends EntityNotFoundException {

    @Serial
    private static final long serialVersionUID = 1L;

    public RoleNotFoundException(String authority) {
        super("Role not found with authority: " + authority);
    }
}

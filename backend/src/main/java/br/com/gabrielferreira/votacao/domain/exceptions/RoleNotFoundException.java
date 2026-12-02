package br.com.gabrielferreira.votacao.domain.exceptions;

import java.io.Serial;
import java.util.UUID;

public class RoleNotFoundException extends EntityNotFoundException {

    @Serial
    private static final long serialVersionUID = 1L;

    public RoleNotFoundException(String authority) {
        super("Role not found with authority: " + authority);
    }

    public RoleNotFoundException(UUID id) {
        super("Role not found with ID: " + id);
    }
}

package com.nutrigest.dao;

import com.nutrigest.model.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioDAO {
    void create(Usuario u) throws Exception;
    void update(Usuario u) throws Exception;
    void delete(int id) throws Exception;
    Optional<Usuario> findById(int id) throws Exception;
    Optional<Usuario> findByUsername(String username) throws Exception;
    List<Usuario> findAll() throws Exception; // <-- Debe estar
}

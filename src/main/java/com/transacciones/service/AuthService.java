package com.transacciones.service;

import com.transacciones.dto.LoginRequestDTO;
import com.transacciones.dto.LoginResponseDTO;
import com.transacciones.entity.Usuario;
import com.transacciones.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AuthService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private JwtService jwtService;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * Realiza el login del usuario y retorna un token JWT
     */
    public LoginResponseDTO login(LoginRequestDTO loginRequest) {
        Optional<Usuario> usuario = usuarioRepository.findByUsuario(loginRequest.getUsuario());
        
        if (usuario.isPresent()) {
            if (passwordEncoder.matches(loginRequest.getPassword(), usuario.get().getPassword())) {
                String token = jwtService.generateToken(loginRequest.getUsuario());
                return new LoginResponseDTO(token, loginRequest.getUsuario(), "Login exitoso");
            }
        }
        
        throw new RuntimeException("Usuario o contraseña incorrectos");
    }
    
    /**
     * Crea un nuevo usuario con contraseña encriptada
     */
    public Usuario crearUsuario(String usuario, String password) {
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUsuario(usuario);
        nuevoUsuario.setPassword(passwordEncoder.encode(password));
        return usuarioRepository.save(nuevoUsuario);
    }
}

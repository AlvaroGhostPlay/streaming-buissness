package com.alvaro.streaming.buissness.services.client;

import com.alvaro.streaming.buissness.entities.*;
import com.alvaro.streaming.buissness.entities.api.dto.*;
import com.alvaro.streaming.buissness.repositories.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RegisterServiceImpl {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private PhoneTypeRepository phoneTypeRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private SecureRandom secureRandom;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JavaMailSender mailSender;                 // spring-boot-starter-mail

    @Autowired
    private AuthenticationManager authenticationManager;

    @Transactional
    public Map<String, Object> saveClientUser(NewUserReq user) {
        Map<String, Object> map = new HashMap<>();
        User u = this.recUser(user);
        String tempPlain = generateTempPassword(10);
        Client c = this.recClient(user);
        u.setClient(c);
        c.setUser(u);
        u.setPassword(passwordEncoder.encode(tempPlain));
        Client clientPru = clientRepository.save(c);
        User userPru = new User();

        if (clientPru != null) {
            userPru =userRepository.save(u);
        } else {
            map.put("error", "No se pudo guardar el Usuario");
            map.put("status", 401);
            return map;
        }
        if (userPru != null) {
            map.put("id", u.getId());
            map.put("message", "Se ha creado tu usuario y contraseña puede consultarlo en tu coreo electronico " + c.getEmail());
            map.put("status", 200);
            sendTempPasswordEmail(c.getEmail(), tempPlain, u.getUsername());
            return map;
        } else {
            map.put("error", "No se pudo guardar el cliente");
            map.put("status", 401);
            return map;
        }

    //return map;
    }

    @Transactional
    public ResponseEntity<?> changePassword(ChangePasswordReq req){
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.username(), req.oldPassword()));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).body(Map.of(
                    "message","Credenciales inválidas",
                    "error","BAD_CREDENTIALS",
                    "status", 401));
        }

        // 2) Cargar usuario y validar flags
        User user = userRepository.findByUsername(req.username())
                .orElse(null);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of(
                    "message","Usuario no encontrado",
                    "error","NOT_FOUND",
                    "status", 404));
        }

        LocalDate today = LocalDate.now();
        boolean expired = user.getPasswordTemporalExpiryDate()!=null
                && today.isAfter(user.getPasswordTemporalExpiryDate());
        if (expired) {
            return ResponseEntity.status(403).body(Map.of(
                    "message","La contraseña temporal expiró. Solicita una nueva o restablece.",
                    "error","TEMPORARY_PASSWORD_EXPIRED",
                    "status", 403));
        }

        if (!user.isNeedChgPass()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message","El usuario no requiere cambio de contraseña",
                    "error","NO_CHANGE_REQUIRED",
                    "status", 405));
        }

        // (Opcional) validar fortaleza de newPassword aquí...

        // 3) Actualizar contraseña
        user.setPassword(passwordEncoder.encode(req.newPassword()));
        user.setNeedChgPass(false);
        user.setPasswordModifiedDate(LocalDate.now());
        user.setPasswordTemporalExpiryDate(null); // limpiamos la temporal
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message","Contraseña actualizada. Ya puedes iniciar sesión.",
                "username", user.getUsername(),
                "status", 200));
    }

    @Transactional
    public ResponseEntity<?> changePasswordEmail(ChangePass change){
        Optional<User> u = userRepository.findByUsername(change.username());

        if (u.isPresent()){
            User user = u.get();
            System.out.println(user.getClient().getEmail());
            System.out.println(change.email());
            if (user.getClient().getEmail().trim().equals(change.email().trim())){
                System.out.println(change.phone());
                boolean ind = false;
                for (Phone phone: user.getClient().getPhones()){
                    if (phone.getNumber().equals(change.phone())){
                        ind =true;
                        break;
                    }
                }
                if (ind == true){
                    String passwordChange = generateTempPassword(10);

                    LocalDate expiracion = LocalDate.now().plusDays(1);
                    user.setPasswordTemporalExpiryDate(expiracion);
                    user.setPassword(passwordEncoder.encode(passwordChange));
                    user.setNeedChgPass(true);

                    this.sendTempPasswordEmail(user.getClient().getEmail(), passwordChange, user.getUsername());
                    userRepository.save(user);

                    return ResponseEntity.ok(Map.of(
                            "menssage", "Contraseña temporal cambiado con éxito enviada a su correo electronico",
                            "username", user.getUsername(),
                            "status", 200
                    ));
                }
            }
        }

       return ResponseEntity.ok(Map.of(
               "menssage", "Error en la validación, información Erronea",
               "status", 404
       ));
    }

    //por el moemnto no se guardara en la base de datos sino que simplemente se enviara al correo que se designo
    public ResponseEntity<?> contac(ContactEmail contactEmail){
        this.sendEmailOfContact(contactEmail.email(), contactEmail.name(),contactEmail.message(),contactEmail.phone());
        return ResponseEntity.ok(Map.of(
                "message", "Se ha enviado un mensaje a nuestras oficinas, te atenderemos en breve por medio de correo electrónico o WhatsApp",
                "status", 200
        ));
    }


    private User recUser(NewUserReq userReq){
        String username = userReq.name1().substring(0,2)
                + userReq.name2().substring(0,2)
                + userReq.lastname1().substring(0,3)
                + userReq.lastname2().substring(0,3)
                + (new Random().nextInt(100) +1);
        LocalDate expiracion = LocalDate.now().plusDays(1);

        User u = new User();

        u.setUsername(username.toUpperCase());
        u.setPasswordCreatedDate(LocalDate.now());
        u.setPasswordTemporalExpiryDate(expiracion);
        u.setNeedChgPass(true);

        // Roles gestionados
        Set<Role> managed = new HashSet<>();
        managed = roleRepository.findByName("ROLE_USER").stream().collect(Collectors.toCollection(LinkedHashSet::new));
        u.setRoles(managed);
        return u;
    }

    private Client recClient(NewUserReq userReq){

        Client c = new Client();

        String name = userReq.name1() + " " + userReq.name2();
        String lastname = userReq.lastname1() + " " + userReq.lastname2();
        c.setName(name);
        c.setLastname(lastname);
        c.setEmail(userReq.email());

        if (userReq.phones() != null){
            List<Phone> phones = new ArrayList<>();
            for (PhoneDto phoneReq : userReq.phones()){
                Phone p = new Phone();
                PhoneType t = attachPhoneType(phoneReq);

                p.setNumber(phoneReq.number());
                p.setClient(c);
                p.setType(t);

                phones.add(p);
            }
            c.setPhones(phones);
        }

        return c;
    }

    private String generateTempPassword(int len) {
        final String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#$%!";
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(alphabet.charAt(secureRandom.nextInt(alphabet.length())));
        }
        return sb.toString();
    }

    /* ========= Helper: adjuntar PhoneType gestionado ========= */
    private PhoneType attachPhoneType(PhoneDto pr) {
        if (pr == null) throw new IllegalArgumentException("phone.type es obligatorio");

        //if (pr.type().id() != null) {
        //  return phoneTypeRepository.getReferenceById(pr.type().id()); // proxy gestionado
        //}
        if (pr.type().code() != null) {
            return phoneTypeRepository.findByCode(pr.type().code())
                    .orElseThrow(() -> new EntityNotFoundException("PhoneType code no existe: " + pr.type()));
        }
        throw new IllegalArgumentException("Debes enviar phone.typeId o phone.typeCode");
    }

    private void sendTempPasswordEmail(String to, String tempPlain, String username) {
        // Nota: mejor práctica es enviar un LINK de “establecer contraseña”.
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject("Tu usuario y contraseña temporal");
        msg.setText("""
        Hola,
        
        Hemos creado tu cuenta. Tu Usuario es:
        
        %s
        
        Hemos creado tu cuenta. Tu contraseña temporal es:

        %s

        Expira en 24 horas. Inicia sesión y se te pedirá cambiarla.
        """.formatted(username, tempPlain));
        mailSender.send(msg);
    }

    private void sendEmailOfContact( String email, String name, String message, String number) {
        // Nota: mejor práctica es enviar un LINK de “establecer contraseña”.
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo("alvarox129.edu@gmail.com");
        msg.setSubject("Respuesta a informacion Streaming GT");
        msg.setText("""
        Usuario ha enviado correo de información
        
        Nombre: %s
        Email: %s
        Número: %s
        Mensaje: %s

        Atiendelo
        """.formatted(name, email, number,message));
        mailSender.send(msg);
    }
}

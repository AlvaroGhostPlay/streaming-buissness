package com.alvaro.streaming.buissness.services.user;

import com.alvaro.streaming.buissness.entities.*;
import com.alvaro.streaming.buissness.entities.api.dto.*;
import com.alvaro.streaming.buissness.entities.api.mapper.UserMapper;
import com.alvaro.streaming.buissness.repositories.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@CrossOrigin
@Service
public class UserServiceDtoImpl implements UserServiceDto{

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PhoneTypeRepository phoneTypeRepository;

    @Autowired
    private PhonesRepository phoneRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SecureRandom secureRandom;

    @Autowired
    private JavaMailSender mailSender;                 // spring-boot-starter-mail
    @Autowired
    private PhonesRepository phonesRepository;
    @Autowired
    private ClientRepository clientRepository;

    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public Page<UserDto> findAllPageable(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        Page<UserDto> userDtos = users.map(userMapper::toDto);
        return userDtos;
    }

    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontro el usuario con el ID: " + id));
        return userMapper.toDto(user);
    }



    @Transactional
    public UserDto save(UserCreateReq userReq) {
        User u = new User();
        String username = userReq.name().split(" ")[0].substring(0,2)
                + userReq.name().split(" ")[1].substring(0,2)
                + userReq.lastname().split(" ")[0].substring(0,3)
                + userReq.lastname().split(" ")[0].substring(0,3)
                + (new Random().nextInt(100) +1);
        String tempPlain = generateTempPassword(10);
        LocalDate expiracion = LocalDate.now().plusDays(1);

        u.setUsername(username.toUpperCase());
        u.setPassword(this.passwordEncoder.encode(tempPlain));
        u.setPasswordTemporalExpiryDate(expiracion);


// Roles gestionados
        Set<Role> managed = new HashSet<>();
        if (userReq.roles() != null) {
            managed = userReq.roles().stream()
                    .map(r -> roleRepository.findByName(r)
                            .orElseThrow(() -> new EntityNotFoundException("Role not found: " + r)))
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        } else {
            managed = roleRepository.findByName("ROLE_USER").stream().collect(Collectors.toCollection(LinkedHashSet::new));
        }
        u.setRoles(managed);


// Phones gestionados
        if (userReq.phones() != null) {

        }
        this.userRepository.save(u);
        //sendTempPasswordEmail(c.getEmail(), tempPlain, u.getUsername());
        return this.toDto(u);
    }

    @Transactional
    public UserDto update(Long id, UserDto userReq) {
        User u = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No se encontro el usuario con el ID: " + id));
        Client c = clientRepository.findById(userReq.client().id()).orElseThrow();
        c.setLastname(userReq.client().lastname());
        c.setName(userReq.client().name());
        c.setEmail(userReq.client().email());

        /*List<Phone> phones = new ArrayList<>();
        if (userReq.client().phones() != null) {
            for (PhoneDto phone : userReq.client().phones()) {

                PhoneType t = this.attachPhoneType(phone);
                Phone p = new Phone();
                p.setId(phone.id());
                p.setNumber(phone.number());
                p.setType(t);
                p.setClient(c);


                phones.add(p);
            }
            c.setPhones(phones);
        }*/

        // ====== sincronizar teléfonos SIN reemplazar la lista ======
        /*if (userReq.client().phones() != null) {
            System.out.println(userReq.client().phones());
            // indexar actuales por id (objetos gestionados)
            Map<Long, Phone> currentById = c.getPhones().stream()
                    .filter(p -> p.getId() != null)
                    .collect(java.util.stream.Collectors.toMap(Phone::getId, java.util.function.Function.identity()));

            // para saber cuáles mantener
            java.util.Set<Long> keepIds = new java.util.HashSet<>();

            for (PhoneDto dto : userReq.client().phones()) {
                if (dto == null || dto.number() == null || dto.number().isBlank()) {
                    continue; // ignora filas vacías del form
                }

                PhoneType t = attachPhoneType(dto); // debe devolver entidad gestionada (findByCode)
                System.out.println(dto.id());

                if (dto.id() != null ) {
                    // UPDATE sobre el mismo objeto gestionado
                    Phone p = currentById.get(dto.id());
                    p.setNumber(dto.number());
                    p.setType(t);
                    keepIds.add(p.getId());
                } else {
                    // INSERT (nuevo)
                    Phone p = new Phone();
                    p.setNumber(dto.number());
                    p.setType(t);
                    p.setClient(c);
                    c.getPhones().add(p); // ojo: agregamos a la colección gestionada
                }
            }
        }*/

        if (userReq.client().phones() != null) {

            // 0) Helpers locales
            java.util.function.Function<String, String> normalize = num ->
                    (num == null) ? "" : num.replaceAll("\\D+", "").trim();
            java.util.function.BiFunction<String, String, String> key = (num, code) ->
                    normalize.apply(num) + "|" + (code == null ? "" : code);

            // 1) Filtra filas vacías y exige type.code si hay número
            var incomingClean = userReq.client().phones().stream()
                    .filter(dto -> dto != null && dto.number() != null && !dto.number().isBlank())
                    .toList();
            for (var dto : incomingClean) {
                if (dto.type() == null || dto.type().code() == null || dto.type().code().isBlank()) {
                    throw new IllegalArgumentException("Cada teléfono con número debe incluir type.code");
                }
            }

            // 2) Índices de los existentes (colección gestionada)
            java.util.Map<Long, Phone> currentById = c.getPhones().stream()
                    .filter(p -> p.getId() != null)
                    .collect(java.util.stream.Collectors.toMap(Phone::getId, java.util.function.Function.identity()));

            java.util.Map<String, Phone> currentByKey = c.getPhones().stream()
                    .collect(java.util.stream.Collectors.toMap(
                            p -> key.apply(p.getNumber(), p.getType() != null ? p.getType().getCode() : null),
                            java.util.function.Function.identity(),
                            (a, b) -> a // si hay duplicados, quédate con el primero
                    ));

            // 3) Conjunto de claves que deben quedar al final (para borrar el resto)
            java.util.Set<String> incomingKeys = new java.util.LinkedHashSet<>();

            // 4) Upsert (update si coincide, sino insert) – intenta primero por id, luego por clave lógica
            for (var dto : incomingClean) {
                String numNorm = normalize.apply(dto.number());
                String code = dto.type().code();
                String k = key.apply(numNorm, code);
                incomingKeys.add(k);

                Phone target = null;
                if (dto.id() != null) target = currentById.get(dto.id());
                if (target == null) target = currentByKey.get(k);

                PhoneType t = attachPhoneType(dto); // debe devolver entidad gestionada

                if (target == null) {
                    // INSERT
                    target = new Phone();
                    target.setClient(c);
                    c.getPhones().add(target);
                }
                // UPDATE (o set de la nueva entidad)
                target.setNumber(numNorm);
                target.setType(t);
            }

            // 5) BORRAR los que NO vienen en el JSON (por clave lógica)
            c.getPhones().removeIf(p -> !incomingKeys.contains(
                    key.apply(p.getNumber(), p.getType() != null ? p.getType().getCode() : null)
            ));
        }
            clientRepository.save(c);
            return userMapper.toDto(userRepository.save(u));
    }


    @Transactional
    public UserDto deleteById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No se encontro el usuario con el ID: " + id));
        user.getRoles().clear();
        userRepository.delete(user);
        return userMapper.toDto(user);
    }

    private String norm(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private String generateTempPassword(int len) {
        final String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#$%!";
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(alphabet.charAt(secureRandom.nextInt(alphabet.length())));
        }
        return sb.toString();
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

    private UserDto toDto(User user) {
        Set<String> roles = user.getRoles().stream()
                .map(Role::getRole)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return null;

        /*return new UserDto(
                user.getId(),
                user.getUsername(),
                roles
        );*/
    }

    /*private PhoneDto toDto(Phone p) {

        PhoneTypeDto typeDTO = null;
        if (p.getType() != null) {
            PhoneType t = p.getType(); // viene inicializado por EntityGraph
            typeDTO = new PhoneTypeDto(t.getCode(), t.getName());
        }
        return new PhoneDto(p.getId(), p.getNumber(), typeDTO);
    }*/

    /*@Override
    public List<UserDto> findByPhonesContaining(String phone) {
        return userRepository.findByPhonesContaining(phone).stream()
                .map(userMapper::toDto).toList();
    }*/
}

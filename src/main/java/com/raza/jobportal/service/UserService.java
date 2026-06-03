package com.raza.jobportal.service;

import com.raza.jobportal.dto.*;
import com.raza.jobportal.entity.User;
import com.raza.jobportal.exception.ResourceNotFoundException;
import com.raza.jobportal.repository.UserRepository;
import com.raza.jobportal.security.JWTService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JWTService jwtService;

    public UserDTO register(registerDTO dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole());
        user.setEmail(dto.getEmail());
        User savedUser = repository.save(user);
        return userToDTO(savedUser);

    }

    public List<UserDTO> findAll() {
        List<User> users = repository.findAll();
        return users
                .stream().
                map(this::userToDTO) //map(user -> convertToDTO(user))  , both are same
                .toList();
    }

    public UserDTO getById(Long id) {
        User user = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));
        return userToDTO(user);
    }

    public UserDTO updateUserById(Long id, updateUserDTO updateUser) {
        User user = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not Found!!"));

        user.setName(updateUser.getName());
        user.setRole(updateUser.getRole());
        user.setEmail(updateUser.getEmail());
        User updatedUser= repository.save(user);

        return userToDTO(updatedUser);
    }

    public ResponseEntity<ApiResponseDTO<Void>> deleteById(Long id) {
        User user = repository.findById(id).orElseThrow(()-> new ResourceNotFoundException("User Not Found!!"));
        repository.delete(user);
        ApiResponseDTO<Void> responseDTO = new ApiResponseDTO<>(true,"deleted successfully",null);
        return ResponseEntity.ok(responseDTO);
    }

    public UserDTO userToDTO(User user){
        return new UserDTO(user.getId(), user.getName(), user.getEmail(), user.getRole(),user.getResumeUrl());
    }

    public String updatePassword(Long id, updatePasswordDTO dto) {
        User user = repository.findById(id).orElseThrow(()->new RuntimeException("User not Found!!"));
        if(!passwordEncoder.matches(            //matches(rawPassword, encodedPassword)
                dto.getOldPassword(),user.getPassword()
                )){
            return "Old password is incorrect";
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        repository.save(user);
        return "Password is updates Successfully";
    }

    public AuthResponseDTO login(LoginDTO dto) {
        User user = repository.findByEmail(dto.getEmail()).orElseThrow(()->new ResourceNotFoundException("User not Found!!"));
        if(!passwordEncoder.matches(dto.getPassword(),user.getPassword())) throw new ResourceNotFoundException("Invalid Password");//matches(rawPassword, encodedPassword)
        String token = jwtService.generateToken(user.getEmail(), user.getRole());
        return new AuthResponseDTO(token, "Login Successful");
    }

    public UserDTO getMe() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();//email from JWT token
        ///because in JWT filter you stored:
        /// new UsernamePasswordAuthenticationToken( email,null,authorities)
        User user = repository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User Not Found!!"));
        return userToDTO(user);
    }

    //uploading resume

    public String uploadResume(Long id, MultipartFile file) throws IOException {
        User user = repository.findById(id).orElseThrow(()->new ResourceNotFoundException("User Not Found!!"));
        //file name
        String fileName = System.currentTimeMillis()+"-"+file.getOriginalFilename();

        Path uploadPath = Paths.get("uploads");

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        //file path
        Path filePath =
                uploadPath.resolve(fileName);

        //save file
        Files.write(filePath,file.getBytes());

        //save path in db
        user.setResumeUrl(fileName);
        repository.save(user);
        return "Resume uploaded successfully";
    }

    public Resource downloadResume(Long id) throws MalformedURLException {
        User user = repository.findById(id)

                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"
                        ));

        Path path = Paths.get(
                "uploads",
                user.getResumeUrl()
        );

        return new UrlResource(
                path.toUri()
        );

    }
}

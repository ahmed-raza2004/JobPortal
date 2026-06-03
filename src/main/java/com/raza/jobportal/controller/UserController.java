package com.raza.jobportal.controller;

import com.raza.jobportal.dto.*;
import com.raza.jobportal.entity.User;
import com.raza.jobportal.service.UserService;
import org.springframework.core.io.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.net.MalformedURLException;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService service;

    @PostMapping("/register")
    public UserDTO register(@Valid @RequestBody registerDTO user){
        return service.register(user);
    }

    @GetMapping
    public List<UserDTO> getAll(){
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<UserDTO>> getById(@PathVariable Long id){

        UserDTO user = service.getById(id);
        ApiResponseDTO<UserDTO> userApiResponseDTO = new ApiResponseDTO<>(true,"user fetch success full",user);
        return ResponseEntity.ok(userApiResponseDTO);


    }

    @PutMapping("{id}")
    public UserDTO updateUserById(@PathVariable Long id,@RequestBody updateUserDTO updateUser){//if it is User then here also you can use @Valid
        return service.updateUserById(id, updateUser);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deleteById(@PathVariable Long id){

        return service.deleteById(id);
    }

    @PutMapping("/{id}/password")
    public String updatePassword(@PathVariable Long id, @RequestBody updatePasswordDTO dto){
        return service.updatePassword(id, dto);
    }

    @PostMapping("/login")
    public AuthResponseDTO login(@Valid @RequestBody LoginDTO dto){
        return service.login(dto);
    }

    @GetMapping("/me")
    public UserDTO getMe(){
        return service.getMe();
    }

    @PutMapping("/upload-resume/{id}")
    public String uploadResume(@PathVariable Long id,@RequestParam("file") MultipartFile file) throws IOException {
        return service.uploadResume(id, file);
    }

    @GetMapping("/resume/{id}")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id) throws MalformedURLException{
        Resource resource = service.downloadResume(id);
        return ResponseEntity.ok()

                .header(
                        HttpHeaders.CONTENT_DISPOSITION,

                        "attachment; filename=\""
                                + resource.getFilename()
                                + "\""
                )

                .body(resource);
    }
}

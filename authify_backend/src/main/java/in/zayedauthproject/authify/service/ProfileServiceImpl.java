package in.zayedauthproject.authify.service;


import in.zayedauthproject.authify.dto.ProfileRequestDto;
import in.zayedauthproject.authify.dto.ProfileResponseDto;
import in.zayedauthproject.authify.entity.UserEntity;
import in.zayedauthproject.authify.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final EmailService emailService;
    @Override
    public ProfileResponseDto createProfile(ProfileRequestDto profileRequest) {
        UserEntity newProfile = convertToUserEntity(profileRequest);
        if(!userRepository.existsByEmail(newProfile.getEmail())) {
            newProfile = userRepository.save(newProfile);
            return convertToProfileResponse(newProfile);
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
    }

    @Override
    public ProfileResponseDto getProfile(String email) {
       UserEntity existingUser =  userRepository.findByEmail(email)
               .orElseThrow(()->new UsernameNotFoundException("User Not Found "+email));
       return convertToProfileResponse(existingUser);
    }

    @Override
    public void sendResetOtp(String email) {
        UserEntity existingEntity = userRepository.findByEmail(email)
                .orElseThrow(()->new UsernameNotFoundException("User Not Found "+email));

        //Generate 6 digit OTP
        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000,1000000));

        //Calculate expiry time (Current time + 5 minutes in milliseconds)
        long expiryTime = System.currentTimeMillis()+(5*60*1000);

        //update the profile/user
        existingEntity.setResetOtp(otp);
        existingEntity.setResetOtpExpireAt(expiryTime);

        //Save into Database
        userRepository.save(existingEntity);

        try{
            emailService.sendResetOtpEmail(existingEntity.getEmail(),otp);
        }catch (Exception ex){
            throw new RuntimeException("Unable to send email");
        }

    }

    @Override
    public void resetPassword(String email, String otp, String newPassword) {
        UserEntity existingEntity = userRepository.findByEmail(email)
                .orElseThrow(()->new UsernameNotFoundException("User Not Found "+email));

        if(existingEntity.getResetOtp() == null || !existingEntity.getResetOtp().equals(otp)){
            throw new RuntimeException("Invalid OTP!");
        }
        if(existingEntity.getResetOtpExpireAt() < System.currentTimeMillis()){
            throw new RuntimeException("OTP Expired");
        }
        existingEntity.setPassword(passwordEncoder.encode(newPassword));
        existingEntity.setResetOtp(null);
        existingEntity.setResetOtpExpireAt(0L);
        userRepository.save(existingEntity);
    }

    @Override
    public void verifyOtp(String email, String otp) {
        UserEntity existingUser =  userRepository.findByEmail(email)
                .orElseThrow(()->new UsernameNotFoundException("User not found: "+email));
        if(existingUser.getVerifyOtp() == null || !existingUser.getVerifyOtp().equals(otp)){
            throw new RuntimeException("Invalid OTP");
        }
        if(existingUser.getVerifyOtpExpireAt() < System.currentTimeMillis()){
            throw new RuntimeException("OTP Expired");
        }
        existingUser.setIsAccountVerified(true);
        existingUser.setVerifyOtp(null);
        existingUser.setVerifyOtpExpireAt(0L);
        userRepository.save(existingUser);
    }

    @Override
    public void sendOtp(String email) {
        UserEntity existingUser =  userRepository.findByEmail(email)
                .orElseThrow(()->new UsernameNotFoundException("User not found: "+email));
        if(existingUser.isIsAccountVerified()){
            return;
        }
        //Generate 6 digit OTP
        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000,1000000));

        //Calculate expiry time (Current time + 24 hours in milliseconds)
        long expiryTime = System.currentTimeMillis()+(24*60*60*1000);

        //Update UserEntity
        existingUser.setVerifyOtp(otp);
        existingUser.setVerifyOtpExpireAt(expiryTime);
        userRepository.save(existingUser);

        try{
            emailService.sendOtpEmail(existingUser.getEmail(),otp);
        }catch (Exception e){
            throw new RuntimeException("Unable to send email");
        }
    }

    private ProfileResponseDto convertToProfileResponse(UserEntity newProfile){
       return ProfileResponseDto.builder()
                .name(newProfile.getName())
                .email(newProfile.getEmail())
                .userId(newProfile.getUserId())
                .isAccountVerified(newProfile.isIsAccountVerified())
                .build();
    }

    private UserEntity convertToUserEntity(ProfileRequestDto request){
        return UserEntity.builder()
                .email(request.getEmail())
                .userId(UUID.randomUUID().toString())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .IsAccountVerified(false)
                .resetOtpExpireAt(0)
                .verifyOtp(null)
                .verifyOtpExpireAt(0)
                .resetOtp(null)
                .build();
    }
}

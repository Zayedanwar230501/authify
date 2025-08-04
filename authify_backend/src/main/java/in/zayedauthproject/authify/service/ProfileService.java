package in.zayedauthproject.authify.service;

import in.zayedauthproject.authify.dto.ProfileRequestDto;
import in.zayedauthproject.authify.dto.ProfileResponseDto;

public interface ProfileService {
     ProfileResponseDto createProfile(ProfileRequestDto profileRequest);
     ProfileResponseDto getProfile(String email);

     void sendResetOtp(String email);

     void resetPassword(String email,String OTP,String newPassword);

     void verifyOtp(String email,String otp);

     void sendOtp(String email);

}

package com.skillswap.dto;
import jakarta.validation.constraints.*;
public class Dtos {
 public record Register(@NotBlank String fullName,@Email @NotBlank String email,@Size(min=8) String password,String bio){}
 public record Login(@Email String email,@NotBlank String password){}
 public record TokenReq(@NotBlank String token){}
 public record ResetReq(@NotBlank String token,@Size(min=8) String newPassword){}
 public record EmailReq(@Email String email){}
 public record SkillReq(@NotBlank String title,@NotBlank String category,String description,String experienceLevel,String availability,@Min(0) int creditPrice){}
 public record InterestReq(@NotBlank String title,String category,String experienceLevel,String goals){}
 public record SwapReq(@NotNull Long requestedSkillId,Long offeredSkillId,@NotNull String method,String message){}
 public record SessionReq(@NotNull Long swapRequestId,@NotNull String scheduledAt,int durationMinutes,String topic){}
 public record MessageReq(@NotBlank String body){}
 public record ReviewReq(@NotNull Long sessionId,@Min(1) @Max(5) int rating,String comment){}
 public record ProfileReq(String fullName,String bio){}
 public record ReportReq(@NotBlank String targetType,@NotNull Long targetId,@NotBlank String reason){}
 public record VerifyReq(@NotNull Long userId,@NotBlank String status){}
 public record PasswordReq(@NotBlank String currentPassword,@Size(min=8) String newPassword){}
}

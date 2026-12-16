package com.skillswap.model;
public class Enums {
 public enum Role { STUDENT, ADMIN, VERIFIER }
 public enum VerificationStatus { PENDING, VERIFIED, REJECTED, REQUIRES_REVIEW }
 public enum TokenType { EMAIL_VERIFY, PASSWORD_RESET }
 public enum SwapMethod { DIRECT, CREDIT }
 public enum SwapStatus { PENDING, ACCEPTED, REJECTED, CANCELLED, COMPLETED, DISPUTED }
 public enum SessionStatus { SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED, DISPUTED }
 public enum TxType { EARN, SPEND, REFUND, ADMIN_ADJUST }
}

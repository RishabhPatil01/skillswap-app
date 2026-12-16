package com.skillswap.controller;
import com.skillswap.model.*; import java.util.*;
public class Views {
 static Map<String,Object> user(User u){ var m=new LinkedHashMap<String,Object>();
  m.put("id",u.id);m.put("fullName",u.fullName);m.put("email",u.email);m.put("role",u.role);
  m.put("collegeName",u.collegeName);m.put("bio",u.bio);m.put("emailVerified",u.emailVerified);
  m.put("verificationStatus",u.verificationStatus); return m; }
 static Map<String,Object> skill(SkillListing s){ var m=new LinkedHashMap<String,Object>();
  m.put("id",s.id);m.put("title",s.title);m.put("category",s.category);m.put("description",s.description);
  m.put("experienceLevel",s.experienceLevel);m.put("availability",s.availability);m.put("creditPrice",s.creditPrice);
  m.put("ownerId",s.owner.id);m.put("ownerName",s.owner.fullName); return m; }
 static Map<String,Object> swap(SwapRequest s){ var m=new LinkedHashMap<String,Object>();
  m.put("id",s.id);m.put("requesterId",s.requester.id);m.put("requesterName",s.requester.fullName);
  m.put("recipientId",s.recipient.id);m.put("recipientName",s.recipient.fullName);
  m.put("requestedSkill",s.requestedSkill.title);m.put("offeredSkill",s.offeredSkill==null?null:s.offeredSkill.title);
  m.put("method",s.method);m.put("creditPrice",s.creditPrice);m.put("status",s.status);m.put("message",s.message); return m; }
 static Map<String,Object> session(ExchangeSession s){ var m=new LinkedHashMap<String,Object>();
  m.put("id",s.id);m.put("swapRequestId",s.swapRequest.id);m.put("teacherName",s.teacher.fullName);
  m.put("learnerName",s.learner.fullName);m.put("scheduledAt",String.valueOf(s.scheduledAt));
  m.put("durationMinutes",s.durationMinutes);m.put("topic",s.topic);m.put("status",s.status);
  m.put("teacherConfirmed",s.teacherConfirmed);m.put("learnerConfirmed",s.learnerConfirmed); return m; }
}

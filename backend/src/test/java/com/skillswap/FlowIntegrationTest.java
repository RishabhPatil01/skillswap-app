package com.skillswap;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
class FlowIntegrationTest {
 @Autowired MockMvc mvc; final ObjectMapper json=new ObjectMapper();
 String registerAndLogin(String name,String email) throws Exception {
  var res=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
    .content("{\"fullName\":\""+name+"\",\"email\":\""+email+"\",\"password\":\"Password@123\"}"))
    .andExpect(status().isOk()).andReturn();
  String token=json.readTree(res.getResponse().getContentAsString()).get("devVerificationToken").asText();
  mvc.perform(post("/api/auth/verify-email").contentType(MediaType.APPLICATION_JSON)
    .content("{\"token\":\""+token+"\"}")).andExpect(status().isOk());
  var login=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
    .content("{\"email\":\""+email+"\",\"password\":\"Password@123\"}"))
    .andExpect(status().isOk()).andReturn();
  return json.readTree(login.getResponse().getContentAsString()).get("token").asText(); }
 @Test void directExchangeFlowAndMessagingLock() throws Exception {
  String a=registerAndLogin("Alice","alice@test.dev"), b=registerAndLogin("Bob","bob@test.dev");
  // duplicate email rejected
  mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
    .content("{\"fullName\":\"Alice2\",\"email\":\"alice@test.dev\",\"password\":\"Password@123\"}"))
    .andExpect(status().isConflict());
  // student cannot access admin
  mvc.perform(get("/api/admin/students").header("Authorization","Bearer "+a)).andExpect(status().isForbidden());
  // B offers UI/UX, A offers Java
  var skillB=mvc.perform(post("/api/skills").header("Authorization","Bearer "+b).contentType(MediaType.APPLICATION_JSON)
    .content("{\"title\":\"UI/UX\",\"category\":\"Design\",\"creditPrice\":5}")).andExpect(status().isOk()).andReturn();
  long skillBId=json.readTree(skillB.getResponse().getContentAsString()).get("id").asLong();
  var skillA=mvc.perform(post("/api/skills").header("Authorization","Bearer "+a).contentType(MediaType.APPLICATION_JSON)
    .content("{\"title\":\"Java\",\"category\":\"Programming\",\"creditPrice\":5}")).andExpect(status().isOk()).andReturn();
  long skillAId=json.readTree(skillA.getResponse().getContentAsString()).get("id").asLong();
  // B cannot edit A's skill (ownership)
  mvc.perform(put("/api/skills/"+skillAId).header("Authorization","Bearer "+b).contentType(MediaType.APPLICATION_JSON)
    .content("{\"title\":\"Hacked\",\"category\":\"X\",\"creditPrice\":0}")).andExpect(status().isForbidden());
  // A requests direct exchange; duplicate rejected
  var swap=mvc.perform(post("/api/swaps").header("Authorization","Bearer "+a).contentType(MediaType.APPLICATION_JSON)
    .content("{\"requestedSkillId\":"+skillBId+",\"offeredSkillId\":"+skillAId+",\"method\":\"DIRECT\"}"))
    .andExpect(status().isOk()).andReturn();
  long swapId=json.readTree(swap.getResponse().getContentAsString()).get("id").asLong();
  mvc.perform(post("/api/swaps").header("Authorization","Bearer "+a).contentType(MediaType.APPLICATION_JSON)
    .content("{\"requestedSkillId\":"+skillBId+",\"offeredSkillId\":"+skillAId+",\"method\":\"DIRECT\"}"))
    .andExpect(status().isConflict());
  // messaging locked before acceptance: no conversations
  mvc.perform(get("/api/conversations").header("Authorization","Bearer "+a))
    .andExpect(status().isOk()).andExpect(content().string("[]"));
  // B accepts -> conversation unlocked
  mvc.perform(post("/api/swaps/"+swapId+"/accept").header("Authorization","Bearer "+b)).andExpect(status().isOk());
  var convs=mvc.perform(get("/api/conversations").header("Authorization","Bearer "+a)).andExpect(status().isOk()).andReturn();
  long convId=json.readTree(convs.getResponse().getContentAsString()).get(0).get("id").asLong();
  mvc.perform(post("/api/conversations/"+convId+"/messages").header("Authorization","Bearer "+a)
    .contentType(MediaType.APPLICATION_JSON).content("{\"body\":\"Hi Bob!\"}")).andExpect(status().isOk());
  // session + two-party completion awards teacher credits exactly once
  var ses=mvc.perform(post("/api/sessions").header("Authorization","Bearer "+a).contentType(MediaType.APPLICATION_JSON)
    .content("{\"swapRequestId\":"+swapId+",\"scheduledAt\":\"2027-01-01T10:00:00Z\",\"durationMinutes\":60,\"topic\":\"UI basics\"}"))
    .andExpect(status().isOk()).andReturn();
  long sesId=json.readTree(ses.getResponse().getContentAsString()).get("id").asLong();
  mvc.perform(post("/api/sessions/"+sesId+"/confirm-complete").header("Authorization","Bearer "+b)).andExpect(status().isOk());
  var done=mvc.perform(post("/api/sessions/"+sesId+"/confirm-complete").header("Authorization","Bearer "+a))
    .andExpect(status().isOk()).andReturn();
  org.junit.jupiter.api.Assertions.assertTrue(done.getResponse().getContentAsString().contains("COMPLETED"));
  var wallet=mvc.perform(get("/api/wallet").header("Authorization","Bearer "+b)).andExpect(status().isOk()).andReturn();
  org.junit.jupiter.api.Assertions.assertEquals(10,json.readTree(wallet.getResponse().getContentAsString()).get("balance").asInt());
 }
}

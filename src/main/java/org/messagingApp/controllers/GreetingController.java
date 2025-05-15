package org.messagingApp.controllers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.messagingApp.models.Greeting;
import org.messagingApp.models.HelloMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.HtmlUtils;

@Controller
public class GreetingController {


  private static final Logger logger = LoggerFactory.getLogger(GreetingController.class);

  @MessageMapping("/hello")
  @SendTo("/topic/greetings")
  public Greeting greeting(HelloMessage message) throws Exception {
    logger.info("Received message: {}", message.getName());
    Thread.sleep(500); // simulated delay
    Greeting response = new Greeting("Hello, " + HtmlUtils.htmlEscape(message.getName()) + "!");
    logger.info("Sending greeting: {}", response.getContent());
    return response;
  }


}

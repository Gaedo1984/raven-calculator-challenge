package com.raven.challenge.calculator.client;

import com.raven.challenge.calculator.dto.client.MailboxLayerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "mailboxLayerClient", url = "${external.api.mailboxlayer.url}")
public interface MailboxLayerClient {

    @GetMapping("/check")
    MailboxLayerResponse validateEmail(
            @RequestParam("access_key") String accessKey,
            @RequestParam("email") String email
    );
}

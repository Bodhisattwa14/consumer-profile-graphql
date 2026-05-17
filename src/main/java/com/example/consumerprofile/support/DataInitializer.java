package com.example.consumerprofile.support;

import com.example.consumerprofile.dto.MnRDetailInput;
import com.example.consumerprofile.repository.MnRDetailRepository;
import com.example.consumerprofile.service.MnRDetailService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final MnRDetailRepository repository;
    private final MnRDetailService mnRDetailService;

    public DataInitializer(MnRDetailRepository repository, MnRDetailService mnRDetailService) {
        this.repository = repository;
        this.mnRDetailService = mnRDetailService;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            mnRDetailService.create(new MnRDetailInput("""
                    {
                      "profile": {
                        "firstName": "Ava",
                        "lastName": "Shaw"
                      },
                      "preferences": {
                        "language": "en",
                        "notifications": {
                          "email": true,
                          "sms": false
                        }
                      },
                      "addresses": [
                        {
                          "type": "home",
                          "city": "Bengaluru"
                        }
                      ]
                    }
                    """));
        }
    }
}

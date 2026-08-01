package com.sirajchaudhary.banking.config;

import com.sirajchaudhary.banking.service.BankAccountServiceImpl;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CxfConfig {

    private final Bus bus;
    private final BankAccountServiceImpl bankAccountService;

    public CxfConfig(Bus bus, BankAccountServiceImpl bankAccountService) {
        this.bus = bus;
        this.bankAccountService = bankAccountService;
    }

    @Bean
    public Endpoint bankAccountEndpoint() {
        EndpointImpl endpoint = new EndpointImpl(bus, bankAccountService);
        endpoint.publish("/bank-account");
        return endpoint;
    }
}
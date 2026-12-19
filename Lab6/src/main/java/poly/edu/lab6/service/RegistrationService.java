package poly.edu.lab6.service;

import poly.edu.lab6.entity.Registration;

import java.util.List;

public interface RegistrationService {

    List<Registration> all();

    Registration find(Long id);

    void save(Registration item);

    void delete(Long id);
}
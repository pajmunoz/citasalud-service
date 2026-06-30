package org.ups.citasalud.infrastructure.web.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.ups.citasalud.domain.model.Patient;
import org.ups.citasalud.domain.port.PatientRepository;

import java.util.List;

@Service
public class PatientUserDetailsService implements UserDetailsService {

    private final PatientRepository patientRepository;

    public PatientUserDetailsService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Patient patient = patientRepository.findByEmail(email)
                .filter(Patient::isActive)
                .orElseThrow(() -> new UsernameNotFoundException("Patient not found: " + email));

        return new User(
                patient.getEmail(),
                patient.getPasswordHash(),
                List.of(new SimpleGrantedAuthority("ROLE_PATIENT"))
        );
    }
}

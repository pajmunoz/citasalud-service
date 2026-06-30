package org.ups.citasalud.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.ups.citasalud.domain.port.AppointmentRepository;
import org.ups.citasalud.domain.port.DoctorRepository;
import org.ups.citasalud.domain.port.NotificationGateway;
import org.ups.citasalud.domain.port.PatientRepository;
import org.ups.citasalud.domain.port.TimeSlotRepository;
import org.ups.citasalud.domain.usecase.BookAppointmentUseCase;
import org.ups.citasalud.domain.usecase.GetAppointmentUseCase;
import org.ups.citasalud.domain.usecase.ListAvailableDoctorsUseCase;
import org.ups.citasalud.domain.usecase.ListAvailableSlotsUseCase;

@Configuration
public class AppConfig {

    @Bean
    public ListAvailableDoctorsUseCase listAvailableDoctorsUseCase(DoctorRepository doctorRepository) {
        return new ListAvailableDoctorsUseCase(doctorRepository);
    }

    @Bean
    public ListAvailableSlotsUseCase listAvailableSlotsUseCase(DoctorRepository doctorRepository,
                                                                TimeSlotRepository timeSlotRepository) {
        return new ListAvailableSlotsUseCase(doctorRepository, timeSlotRepository);
    }

    @Bean
    public BookAppointmentUseCase bookAppointmentUseCase(AppointmentRepository appointmentRepository,
                                                          TimeSlotRepository timeSlotRepository,
                                                          DoctorRepository doctorRepository,
                                                          PatientRepository patientRepository,
                                                          NotificationGateway notificationGateway) {
        return new BookAppointmentUseCase(appointmentRepository, timeSlotRepository,
                doctorRepository, patientRepository, notificationGateway);
    }

    @Bean
    public GetAppointmentUseCase getAppointmentUseCase(AppointmentRepository appointmentRepository) {
        return new GetAppointmentUseCase(appointmentRepository);
    }
}

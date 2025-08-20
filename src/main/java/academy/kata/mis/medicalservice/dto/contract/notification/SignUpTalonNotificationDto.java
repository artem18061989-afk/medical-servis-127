package academy.kata.mis.medicalservice.dto.contract.notification;

import academy.kata.mis.medicalservice.dto.contract.patient.SignUpForTalonResp;
import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;

import java.time.LocalDateTime;

public record SignUpTalonNotificationDto(SignUpForTalonResp signUpForTalonResp) {
    @Override
    public String toString() {
        PersonShortDto doctor = signUpForTalonResp.talon().doctor().person();
        LocalDateTime time = signUpForTalonResp.talon().dateTime();
        Long talonId = signUpForTalonResp.talon().id();
        String address = signUpForTalonResp.talon().organization().address();
        CabinetShortDto cabinet = signUpForTalonResp.talon().doctor().cabinet();
        return String.format("""
        Здравствуйте!

        Вы записаны на приём к врачу: %s %s

        Дата и время: %s
        Адрес клиники: %s
        Номер талона: %d
        Кабинет: %s

        Если вы не сможете прийти — пожалуйста, отмените запись заранее.

        С уважением,
        Медицинский сервис MIS
        """,
                doctor.lastName(),
                doctor.firstName(),
                time.format(java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy, HH:mm")),
                address,
                talonId,
                cabinet.number()
        );
    }
}

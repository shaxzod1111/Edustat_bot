package com.example.Edustat_bot.config;

import com.example.Edustat_bot.entity.Institution;
import com.example.Edustat_bot.service.InstitutionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class Loader implements CommandLineRunner {

    private final InstitutionService institutionService;

    @Override
    public void run(String... args) {
        try {
            if (institutionService.getInstitutionsByCategory("nodavlat_oliygoh").isEmpty()) {
                initInstitutions();
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    private void initInstitutions() {
        List<Institution> list = new ArrayList<>();
        list.addAll(getNodavlatInstitutions());
        list.addAll(getDavlatInstitutions());
        list.addAll(getLitseylar());
        list.addAll(getKasbHunarMaktablari());
        list.addAll(getTexnikumlar());
        list.addAll(getXususiyMaktablar());
        list.addAll(getKollejlar());

        institutionService.saveAllInstitutions(list);
    }

    private List<Institution> getNodavlatInstitutions() {
        return List.of(
                create("OXU", "nodavlat_oliygoh", "1", "34", 1),
                create("Perfect university", "nodavlat_oliygoh", "1", "36", 2),
                create("ISFT", "nodavlat_oliygoh", "1", "22", 3),
                create("Sarbon universiteti", "nodavlat_oliygoh", "1", "44", 4),
                create("Abu Rayhon Beruniy universiteti", "nodavlat_oliygoh", "1", "1", 5),
                create("UBS", "nodavlat_oliygoh", "1", "65", 6),
                create("Alfraganus", "nodavlat_oliygoh", "1", "3", 7),
                create("XIU", "nodavlat_oliygoh", "1", "71", 8),
                create("Ijtimoiy va siyosiy fanlar instituti", "nodavlat_oliygoh", "1", "20", 9),
                create("TITU", "nodavlat_oliygoh", "1", "58", 10)
        );
    }

    private List<Institution> getDavlatInstitutions() {
        return List.of(
                create("Huquqni muhofaza qilish davlat akademiyasi", "davlat_oliygohi", "6", "1287", 1),
                create("Navoiy davlat konchilik va texnologiyalar universiteti", "davlat_oliygohi", "6", "1267", 2),
                create("Namangan davlat chet tillari instituti", "davlat_oliygohi", "6", "1263", 3),
                create("Milliy esterada san'ati instituti", "davlat_oliygohi", "6", "1240", 4),
                create("Cyber university", "davlat_oliygohi", "6", "1246", 5),
                create("JIDU", "davlat_oliygohi", "6", "1256", 6),
                create("SamDU", "davlat_oliygohi", "6", "1303", 9),
                create("Chirchiq davlat pedagogika universiteti", "davlat_oliygohi", "6", "1245", 10)
        );
    }

    private List<Institution> getLitseylar() {
        return List.of(
                create("IIV 2-son Toshkent akademik litseyi", "akademik_litsey", "4", "534", 1),
                create("IIV Andijon akademik litseyi", "akademik_litsey", "4", "540", 2),
                create("IIV Samarqand akademik litseyi", "akademik_litsey", "4", "502", 7),
                create("IIV Jizzax akademik litseyi", "akademik_litsey", "4", "516", 10)
        );
    }

    private List<Institution> getKasbHunarMaktablari() {
        return List.of(
                create("Mirzacho'l kasb-hunar maktabi", "kasb_hunar_maktabi", "3", "294", 1),
                create("Jizzax shahar kasb-hunar maktabi", "kasb_hunar_maktabi", "3", "259", 3),
                create("Amudaryo 1-son kasb-hunar maktabi", "kasb_hunar_maktabi", "3", "159", 9)
        );
    }

    private List<Institution> getTexnikumlar() {
        return List.of(
                create("Jizzax shahar 2-son politexnikumi", "texnikum", "5", "781", 1),
                create("Toshkent transport texnikumi", "texnikum", "5", "1115", 4),
                create("Toshkent pedagogika texnikumi", "texnikum", "5", "1111", 10)
        );
    }

    private List<Institution> getXususiyMaktablar() {
        return List.of(
                create("Al-Beruniy international school", "xususiy_maktab", "7", "1339", 1),
                create("Wisdom school", "xususiy_maktab", "7", "1508", 3),
                create("Advantage school", "xususiy_maktab", "7", "1338", 10)
        );
    }

    private List<Institution> getKollejlar() {
        return List.of(
                create("Angor pedagogika kolleji", "kollej", "2", "107", 1),
                create("Baxmal 2-son pedagogika kolleji", "kollej", "2", "109", 2),
                create("Ishtixon pedagogika kolleji", "kollej", "2", "112", 3),
                create("Kattaqo'rg'on pedagogika kolleji", "kollej", "2", "114", 4),
                create("Marg'ilon pedagogika kolleji", "kollej", "2", "115", 5)
        );
    }

    private Institution create(String name, String category, String pollType, String pollId, int displayOrder) {
        Institution inst = new Institution();
        inst.setName(name);
        inst.setCategory(category);
        inst.setPollType(pollType);
        inst.setPollId(pollId);
        inst.setPollUrl("https://t.me/edustatbot?start=poll_" + pollType + "_" + pollId);
        inst.setDisplayOrder(displayOrder);
        return inst;
    }
}
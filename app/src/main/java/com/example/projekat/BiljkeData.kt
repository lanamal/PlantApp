package com.example.projekat

object BiljkeData {
    private var instance: BiljkeData? = null
    fun getInstance(): BiljkeData {
        if(instance == null) {
            instance = BiljkeData
        }
        return instance!!
    }
    fun dobaviBiljke(): List<Biljka> {
        return biljke.toList()
    }

    val biljke = mutableListOf(
        Biljka(
            naziv = "Bosiljak (Ocimum basilicum)",
            family = "Lamiaceae (usnate)",
            medicinskoUpozorenje = "Može iritati kožu osjetljivu na sunce. Preporučuje se oprezna upotreba pri korištenju ulja bosiljka.",
            medicinskeKoristi = listOf(MedicinskaKorist.SMIRENJE, MedicinskaKorist.REGULACIJAPROBAVE),
            profilOkusa = ProfilOkusaBiljke.BEZUKUSNO,
            jela = listOf("Salata od paradajza", "Punjene tikvice"),
            klimatskiTipovi = listOf(KlimatskiTip.SREDOZEMNA, KlimatskiTip.SUBTROPSKA),
            zemljisniTipovi = listOf(Zemljiste.PJESKOVITO, Zemljiste.ILOVACA),
            onlineChecked = false
        ),
        Biljka(
            naziv = "Nana (Mentha spicata)",
            family = "Lamiaceae (metvice)",
            medicinskoUpozorenje = "Nije preporučljivo za trudnice, dojilje i djecu mlađu od 3 godine.",
            medicinskeKoristi = listOf(MedicinskaKorist.PROTUUPALNO, MedicinskaKorist.PROTIVBOLOVA),
            profilOkusa = ProfilOkusaBiljke.MENTA,
            jela = listOf("Jogurt sa voćem", "Gulaš"),
            klimatskiTipovi = listOf(KlimatskiTip.SREDOZEMNA, KlimatskiTip.UMJERENA),
            zemljisniTipovi = listOf(Zemljiste.GLINENO, Zemljiste.CRNICA),
            onlineChecked = false
        ),
        Biljka(
            naziv = "Kamilica (Matricaria chamomilla)",
            family = "Asteraceae (glavočike)",
            medicinskoUpozorenje = "Može uzrokovati alergijske reakcije kod osjetljivih osoba.",
            medicinskeKoristi = listOf(MedicinskaKorist.SMIRENJE, MedicinskaKorist.PROTUUPALNO),
            profilOkusa = ProfilOkusaBiljke.AROMATICNO,
            jela = listOf("Čaj od kamilice"),
            klimatskiTipovi = listOf(KlimatskiTip.UMJERENA, KlimatskiTip.SUBTROPSKA),
            zemljisniTipovi = listOf(Zemljiste.PJESKOVITO, Zemljiste.KRECNJACKO),
            onlineChecked = false
        ),
        Biljka(
            naziv = "Ružmarin (Rosmarinus officinalis)",
            family = "Lamiaceae (metvice)",
            medicinskoUpozorenje = "Treba ga koristiti umjereno i konsultovati se sa ljekarom pri dugotrajnoj upotrebi ili upotrebi u većim količinama.",
            medicinskeKoristi = listOf(MedicinskaKorist.PROTUUPALNO, MedicinskaKorist.REGULACIJAPRITISKA),
            profilOkusa = ProfilOkusaBiljke.AROMATICNO,
            jela = listOf("Pečeno pile", "Grah", "Gulaš"),
            klimatskiTipovi = listOf(KlimatskiTip.SREDOZEMNA, KlimatskiTip.SUHA),
            zemljisniTipovi = listOf(Zemljiste.SLJUNKOVITO, Zemljiste.KRECNJACKO),
            onlineChecked = false
        ),
        Biljka(
            naziv = "Lavanda (Lavandula angustifolia)",
            family = "Lamiaceae (metvice)",
            medicinskoUpozorenje = "Nije preporučljivo za trudnice, dojilje i djecu mlađu od 3 godine. Također, treba izbjegavati kontakt lavanda ulja sa očima.",
            medicinskeKoristi = listOf(MedicinskaKorist.SMIRENJE, MedicinskaKorist.PODRSKAIMUNITETU),
            profilOkusa = ProfilOkusaBiljke.AROMATICNO,
            jela = listOf("Jogurt sa voćem"),
            klimatskiTipovi = listOf(KlimatskiTip.SREDOZEMNA, KlimatskiTip.SUHA),
            zemljisniTipovi = listOf(Zemljiste.PJESKOVITO, Zemljiste.KRECNJACKO),
            onlineChecked = false
        ),
        Biljka(
            naziv = "Đumbir (Zingiber officinale)",
            family = "Liliaceae (ljiljani)",
            medicinskoUpozorenje = "Uzimanje đumbira može povećati rizik od krvarenja.",
            medicinskeKoristi = listOf(MedicinskaKorist.PROTIVBOLOVA, MedicinskaKorist.REGULACIJAPROBAVE),
            profilOkusa = ProfilOkusaBiljke.KORIJENASTO,
            jela = listOf("Krem juha", "Čokoladna torta"),
            klimatskiTipovi = listOf(KlimatskiTip.TROPSKA),
            zemljisniTipovi = listOf(Zemljiste.PJESKOVITO, Zemljiste.GLINENO),
            onlineChecked = false
        ),
        Biljka(
            naziv = "Valerijana (Valeriana officinalis)",
            family = "Valerianaceae (odoljeni)",
            medicinskoUpozorenje = "Ovu biljku nije preporučljivo konzumirati prije vožnje automobila ili rada koji traže koncentraciju, jer zbog uspavljujućeg dejstva smanjuje pažnju.",
            medicinskeKoristi = listOf(MedicinskaKorist.SMIRENJE, MedicinskaKorist.REGULACIJAPRITISKA),
            profilOkusa = ProfilOkusaBiljke.GORKO,
            jela = listOf("Riba", "Čaj"),
            klimatskiTipovi = listOf(KlimatskiTip.TROPSKA),
            zemljisniTipovi = listOf(Zemljiste.CRNICA, Zemljiste.ILOVACA),
            onlineChecked = false
        ),
        Biljka(
            naziv = "Šipak (Rosa canina)",
            family = "Rosaceae (ruže)",
            medicinskoUpozorenje = "Pretjerana konzumacija ovog voća uzrokuje mučninu, povraćanje, bolove u stomaku.",
            medicinskeKoristi = listOf(MedicinskaKorist.PODRSKAIMUNITETU, MedicinskaKorist.PROTIVBOLOVA, MedicinskaKorist.REGULACIJAPROBAVE),
            profilOkusa = ProfilOkusaBiljke.SLATKI,
            jela = listOf("Pekmez", "Pita", "Marmelada"),
            klimatskiTipovi = listOf(KlimatskiTip.SUBTROPSKA),
            zemljisniTipovi = listOf(Zemljiste.CRNICA, Zemljiste.GLINENO),
            onlineChecked = false
        ),
        Biljka(
            naziv = "Hren (Armoracia rusticana)",
            family = "Brassicaceae (krstašice)",
            medicinskoUpozorenje = "Zbog sadržaja izotiocijanata moguće je iritativno i alergijsko djelovanje.",
            medicinskeKoristi = listOf(MedicinskaKorist.PROTUUPALNO),
            profilOkusa = ProfilOkusaBiljke.LJUTO,
            jela = listOf("Senf", "Piletina u umaku", "Salata"),
            klimatskiTipovi = listOf(KlimatskiTip.PLANINSKA),
            zemljisniTipovi = listOf(Zemljiste.PJESKOVITO, Zemljiste.ILOVACA),
            onlineChecked = false
        ),
        Biljka(
            naziv = "Limun (Citrus limon)",
            family = "Rutaceae (rutovke)",
            medicinskoUpozorenje = "Limun može naštetiti zubima.",
            medicinskeKoristi = listOf(MedicinskaKorist.PODRSKAIMUNITETU, MedicinskaKorist.PROTUUPALNO, MedicinskaKorist.PROTIVBOLOVA),
            profilOkusa = ProfilOkusaBiljke.CITRUSNI,
            jela = listOf("Juha", "Salata", "Torta"),
            klimatskiTipovi = listOf(KlimatskiTip.SREDOZEMNA),
            zemljisniTipovi = listOf(Zemljiste.ILOVACA, Zemljiste.PJESKOVITO),
            onlineChecked = false
        ),
    )
}

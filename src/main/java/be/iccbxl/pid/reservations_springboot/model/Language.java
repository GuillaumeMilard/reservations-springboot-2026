package be.iccbxl.pid.reservations_springboot.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Language {

    EN("Anglais"),
    FR("Français"),
    NL("Néerlandais");

    private final String description;

}

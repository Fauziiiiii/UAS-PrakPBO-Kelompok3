package prevo.core;

import prevo.core.enums.UserRole;

/** Pelaku yang sedang login. Dipakai interface lintas modul, bukan {@code int actorId}. */
public record Actor(int id, UserRole role) {
}

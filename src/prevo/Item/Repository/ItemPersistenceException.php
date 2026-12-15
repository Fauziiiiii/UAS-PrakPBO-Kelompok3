<?php
// Dilempar repository saat penyimpanan gagal, agar service tidak bergantung pada PDOException.

class ItemPersistenceException extends RuntimeException {
}

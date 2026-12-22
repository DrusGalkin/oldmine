package main

import (
	"auth/internal/app"
	"auth/pkg/database"
	"log"
)

func main() {
	db := database.PostgresInit()
	defer db.Close()

	server := app.MinecraftRegistration(db)
	log.Printf("Minecraft registration check listening on %s", server.Addr)
	if err := server.ListenAndServe(); err != nil {
		log.Printf("Minecraft registration check stopped: %v", err)
	}
}

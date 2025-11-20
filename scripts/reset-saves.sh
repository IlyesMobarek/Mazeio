#!/usr/bin/env bash

# Nettoie les slots de sauvegarde locaux (progression + parent) sans supprimer les dossiers.
set -euo pipefail

PROGRESSION_DIR="${HOME}/.maze_sae_saves"
PARENT_DIR="${HOME}/.maze_sae_parent_saves"

clear_slots() {
  local dir="$1"
  if [ -d "$dir" ]; then
    rm -f "${dir}"/slot*.json 2>/dev/null || true
  else
    mkdir -p "$dir"
  fi
}

clear_slots "$PROGRESSION_DIR"
clear_slots "$PARENT_DIR"

echo "Sauvegardes vidées dans:"
echo "  - $PROGRESSION_DIR"
echo "  - $PARENT_DIR"

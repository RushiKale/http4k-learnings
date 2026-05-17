#!/usr/bin/env bash

set -euo pipefail
IFS=$'\n\t'

install_node_dependencies() {
  if [[ -e ~/.nvm/nvm.sh ]]; then
    # export the nvm shell to this bash script
    . ~/.nvm/nvm.sh
    nvm use
  fi

  local FRONTEND_DIR="$1"

  SYNC_NODE_DEPENDENCIES=${SYNC_NODE_DEPENDENCIES:-false}
  if [[ "$SYNC_NODE_DEPENDENCIES" = "true" || ! (-d "$FRONTEND_DIR/node_modules" ) ]]; then
	  echo "Install Node dependencies for wbapp: npm ci --prefix $FRONTEND_DIR"
	  npm config set engine-strict true
	  npm ci --prefix "$FRONTEND_DIR"
  else
	  echo "skipping sync of webapp node modules"
  fi
}

hotreload_frontend() {
  local FRONTEND_DIR="$1"
  install_node_dependencies "$FRONTEND_DIR"
  echo "npm run watch of $FRONTEND_DIR"
  cd $FRONTEND_DIR; npm run watch &
  cd -
}

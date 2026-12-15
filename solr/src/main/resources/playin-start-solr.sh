#!/usr/bin/env bash

echo "Preparing to start solr"
if [[ -z "$ZK_HOST" ]]
then
  echo "No ZK_HOST var set, starting standalone solr"
  solr-precreate playin /conf/playin
else
  echo "ZK_HOST set, Starting playin solr in cloud mode!"

  wait-for-zookeeper.sh

  (
      until curl -fsS --max-time 2 \
          "http://localhost:8983/solr/admin/info/system" > /dev/null; do
          sleep 2
      done
      # Create playin-collection
      echo "### CREATING PLAYIN COLLECTION ###"
      solr create -c playin -d /conf/playin/conf/
  ) &


  # TODO not always ready even after wait-for-zookeeper.sh
  # Upload config to zk

  echo "### UPLOADING CONFIGSET PLAYIN ###"
  solr zk upconfig -d /conf/playin/conf/ -n playin

  # Start Solr
  solr-foreground
fi

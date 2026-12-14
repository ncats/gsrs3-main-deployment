#!/usr/bin/perl
use strict;
use warnings;
use v5.10; 
use JSON;
my $api_base_url=$ENV{API_BASE_URL} || 'http://localhost:8081/ginas/app';
my $entity=$ENV{ENTITY} || 'substances';
my $page_size=$ENV{PAGE_SIZE} || 1000;
my $warnings=$ENV{WARNINGS} || 1;

# ===== 
my $skip=0;
my $c=0;
my $total_processed=0;

while (1) { 
        $skip=$c*$page_size;
        $c++;
        # say "page $c skip $skip"; 
        my $content = `curl -ks "$api_base_url/api/v1/$entity/search?simpleSearchOnly=true&view=key&top=$page_size&skip=$skip" --compressed`;  
        my $json = decode_json($content);
        if(defined($json->{count}) && $json->{count} gt 0) { 
          for my $item (@{$json->{content}}) { 
             say $item->{idString};
          }
          $total_processed=$total_processed+$json->{count};
          warn "Subtotal processed: $total_processed\n" if ($warnings); 
        } else {
             warn "Grand total processed: $total_processed\n" if ($warnings); 
             last;
        }
}



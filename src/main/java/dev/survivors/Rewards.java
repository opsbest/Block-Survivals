package dev.survivors;

import java.util.*;

final class Rewards {
    private static final int[] WEIGHTS = {12, 9, 5, 2, 1};

    static List<Upgrade> draw(Random rng, int[] levels, int level, List<Upgrade> previous, boolean trophy) {
        var pool = new ArrayList<Upgrade>();
        for (Upgrade u : Upgrade.values()) {
            if (levels[u.ordinal()] >= u.max()) continue;
            if (u.enchantment()) continue;
            if ((u==Upgrade.MASTERY || u==Upgrade.STORM || u==Upgrade.CATALYST) && levels[Upgrade.MACE.ordinal()]==0) continue;
            if (u==Upgrade.SHATTER && levels[Upgrade.FROST.ordinal()]+levels[Upgrade.FROSTSTEP.ordinal()]==0) continue;
            if (u==Upgrade.CINDER && levels[Upgrade.EMBER.ordinal()]+levels[Upgrade.METEOR.ordinal()]==0) continue;
            pool.add(u);
        }
        if (previous!=null && pool.size()>=6) pool.removeAll(previous);
        var choices = new ArrayList<Upgrade>();
        if (previous==null && level==2) {
            for (Upgrade u : List.of(Upgrade.MACE,Upgrade.HALO)) if (pool.remove(u)) choices.add(u);
        }
        if (previous==null && level==3 && pool.remove(Upgrade.BLAST)) choices.add(Upgrade.BLAST);
        if(previous==null && !trophy && level%6==0 && pool.remove(Upgrade.SWORD)) choices.add(Upgrade.SWORD);
        if(previous==null && !trophy && level%6==4 && pool.remove(Upgrade.MASTERY)) choices.add(Upgrade.MASTERY);
        while (choices.size()<3 && !pool.isEmpty()) {
            boolean armor = choices.stream().noneMatch(Upgrade::gear) && level%2==0 && !trophy && pool.stream().anyMatch(Upgrade::gear);
            boolean rare = rng.nextDouble() < (trophy ? .12 : .015);
            var eligible = pool.stream().filter(u -> !armor || u.gear()).toList();
            var candidates = eligible.stream().filter(u -> (u.tier(levels[u.ordinal()]+1)==4)==rare).toList();
            if (candidates.isEmpty()) candidates = eligible;
            int total = 0;
            Upgrade pick = null;
            for (Upgrade u : candidates) {
                int n = levels[u.ordinal()];
                int weight = WEIGHTS[u.tier(n+1)] * (n>0 ? 2 : 1);
                if (u==Upgrade.SWORD || (u==Upgrade.BLAST && n==0)) weight *= 3;
                if (u==Upgrade.MASTERY || u==Upgrade.FAN || u==Upgrade.RING || u==Upgrade.PULSE) weight *= 3;
                if (trophy && u.tier(n+1)>=2) weight *= 3;
                total += weight;
                if (rng.nextInt(total)<weight) pick = u;
            }
            choices.add(pick);
            pool.remove(pick);
        }
        return List.copyOf(choices);
    }
}

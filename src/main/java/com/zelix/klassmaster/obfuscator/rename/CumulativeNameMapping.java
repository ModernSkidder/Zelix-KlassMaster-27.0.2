package com.zelix.klassmaster.obfuscator.rename;

import com.zelix.klassmaster.util.TwoKeyMap;
import com.zelix.klassmaster.util.ZKMUtils;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

public class CumulativeNameMapping extends ComposableNameMapping {
    @Override
    public int composeWith(Map map1) {
        if (super.mapping == null) {
            super.mapping = ZKMUtils.copyToHashMap(map1);
        } else if (map1 != null && map1.size() > 0) {
            TwoKeyMap twoKeyMap = new TwoKeyMap(super.mapping.size());
            Iterator iterator = super.mapping.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry = (Entry) iterator.next();
                Object key = entry.getKey();
                Object value = entry.getValue();
                twoKeyMap.putValue(value, key, key);
            }

            iterator = map1.entrySet().iterator();

            while (iterator.hasNext()) {
                Entry entry1 = (Entry) iterator.next();
                Object key2 = entry1.getKey();
                Object value2 = entry1.getValue();
                Map map2 = twoKeyMap.getInnerMap(key2);
                if (map2 != null) {
                    for (Object context : map2.keySet()) {
                        super.mapping.put(context, value2);
                    }
                } else {
                    super.mapping.put(key2, value2);
                }
            }
        }

        return this.getMappingSize();
    }
}

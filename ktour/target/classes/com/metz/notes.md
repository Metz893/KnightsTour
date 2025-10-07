# Maps
A map is a data structure that contains key-value pairs. You can think of it like an array where the indices are values that we choose.

We declare maps

```java
Hashmap<Key, Value> map = new HashMap();
```

Accesing elements in a map

```java
map.get(key);
```

Does an entry exist
```java
map.containsKey(key);
```

Add things to the map
```java
math.put(key, value);
```

Get all the keys to loop through them
```java
HashSet<Key> keys = map.keySet();

(for Key current : keys) {

}
```

What is a set?
- A data datastructure where duplicates are NOT allowed

In KnightsTour what does our map look like
```Java
HashMap<Location, ArrayList<Location>> exhaustedList = new HashMap();
```

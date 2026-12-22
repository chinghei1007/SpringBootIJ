Jpa default providing `findById`, `findAll`, `save`, `saveAll`, `existsById`, `count`, `deleteById`, `deleteAll`, `flush`

To create a student - do
```java
Student student = Student.builder().user(username).classGroup(group).build();
    
studentRepository.save(student);
```
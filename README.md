# Домашнее задание по алгоритмам

Выполнил Парахин Николай

### Задание 1: GeneratePreset.generate

Метод содержит в себе решение в несколько этапов, а именно:
* сортировка типов юнитов по двум параметрам
* создание рандомизированного расположения юнитов
* создание нвых юнитов с учетом сортировки, ограничений и их сгенерированного
расположения

#### Сортировка типов юнитов

Сортировка происходит с использованием стандартного sort в Java для List, который
использует TimSort. Сложность TimSort O(nlogn): сочетает в себе сортировку слиянием и сортировку
вставками.

Ровно как по заданию, нужно сделать правильно компаратор, чтобы в первую очередь
сравнение происходило по силе атаки, а затем по здоровью.

Т.к. нам необходимо идти от самого сильного юнита к самому слабому, меняем
в компараторе коэффициенты местами.


```java
unitList.sort((u1, u2) -> {
var eff1 = (double) u1.getBaseAttack() / u1.getCost();
var eff2 = (double) u2.getBaseAttack() / u2.getCost();

if (Double.compare(eff2, eff1) != 0) {
    return Double.compare(eff2, eff1);
}

var hpEff1 = (double) u1.getHealth() / u1.getCost();
var hpEff2 = (double) u2.getHealth() / u2.getCost();

return Double.compare(hpEff2, hpEff1);
});
```

#### Расположение юнитов

Тут я использовал трюк. Написал формулу, благодаря которой можно по индексам находить
координату юнита.

```java
 private Coordinate getCoordFromIndex(int index) {
        return new Coordinate(index % 3, index / 3);
    }
```

Дальше сгенерировал индексы местоположения и перемешал их методом shuffle.
Данный метод реализует алгоритм Фишера-Йетса, который имеет сложность O(n). Он генерирует
случайную перестановку элементов в списке или массиве.


```java
List<Integer> data = new ArrayList<>();

for (int i = 0; i < MAX_CELLS; i++) {
    data.add(i);
}

Collections.shuffle(data);
```

#### Создание новых юнитов

После выполнения кода выше происходит итерация по типам юнитов
```java
for (Unit unit : unitList) {
    for (int i = 0; i < MAX_UNITS; i++) { ... }
}
```

Там же происходит создание новых по типам, а также копирование координат: есть
внешний индекс, благодаря которому происходит доступ к перемешанному списку индексов
координат.

Сложность всего двойного цикла: O(n * MAX_UNITS) = O(n), так как MAX_UNITS константа.

В итоге сложность алгоритма O(nlogn): нет зависимости от MAX_UNITS или MAX_CELLS, и превалирует алгоритм сортировки.

### Задание 2: SimulateBattle.simulate

Главная идея в том, что нам не обязательно сортировать каждый раз в цикле списки с юнитами: у них сила фиксирована
и можно отсортировать в самом начале.

Сортируем TimSort наши поверхностные копии двух армий юнитов.
```java
sortedPlayerArmy.sort((u1,u2) -> Integer.compare(u2.getBaseAttack(), u1.getBaseAttack()));
sortedComputerArmy.sort((u1,u2) -> Integer.compare(u2.getBaseAttack(), u1.getBaseAttack()));
```
Сложность O(nlogn+mlogm).

Формируем очереди из живых юнитов. Перебираются все юниты игрока и компьютера. Сложность: O(n + m) на один проход. Переключение между игроком и компьютером (isPlayer) это константная операция.
Добавление живых юнитов в aliveUnits это O(1) на юнит -> cложность формирования очереди: O(n + m)
```java
while (i < maxI || j < maxJ) {
    if (isPlayer && !finishPlayer) {
        if (sortedPlayerArmy.get(i).isAlive()) {
            aliveUnits.add(sortedPlayerArmy.get(i));
            isPlayer = false;
            playerAlive = true;
        }
        i++;
        if (i >= maxI) {
            finishPlayer = true;
        }
    } else if (!isPlayer && !finishComputer) {
        if (sortedComputerArmy.get(j).isAlive()) {
            aliveUnits.add(sortedComputerArmy.get(j));
            isPlayer = true;
            computerAlive = true;
        }
        j++;
        if (j >= maxJ) {
            finishComputer = true;
        }
    } else {
        if (finishPlayer) {
            isPlayer = false;
        }
        if (finishComputer) {
            isPlayer = true;
        }
    }
}
```

Основной цикл битвы повторяется, пока есть живые юниты в обеих армиях.
Каждый живой юнит атакует один раз => O(n + m)

```java
while (true) {
    ...
    for (Unit unit : aliveUnits) {
        if (!unit.isAlive()) continue;
        Unit target = unit.getProgram().attack();
        printBattleLog.printBattleLog(unit,target);
    }
}
```

Итоговая сложность для внешнего цикла: O((n+m)(n+m)) в худшем случае, когда каждый атакует каждого.
n -- команда компьютера, m -- команда игрока => N = n + m -- всех юнитов
=>  O(N^2)

Итогово алгоритм можно оценить так: O(nlogn+mlogm+N^2) => O(N^2) (за квадрат).

### Задача 3: SuitableForAttackUnitsFinderImpl.getSuitableUnits
Для каждого ряда создаём all_cells множество всех возможных координат по Y.
O(Y_MAX) = O(1)
```java
for (List<Unit> row : unitsByRow) {
    HashSet<Integer> all_cells = new HashSet<>();
    for (int i = 0; i < Y_MAX; i++) all_cells.add(i);
```
Дальше проходим по всем живым юнитам ряда, убираем координаты занятых клеток из all_cells,
после этого all_cells содержит свободные позиции в ряду.
C операций remove в HashSet => O(1) на операцию => O(C)
```java
for (Unit unit: row) {
    if (unit.isAlive()) {
        all_cells.remove(unit.getyCoordinate());
    }
}
```

Для каждого юнита проверяется, есть ли свободная клетка перед ним в направлении атаки.
C операций contains в HashSet => O(1) на операцию => O(C)
```java
for (Unit unit : row) {
    if (isLeftArmyTarget) {
        if (all_cells.contains(unit.getyCoordinate() - 1)) {
            result.add(unit);
        }
    } else {
        if (all_cells.contains(unit.getyCoordinate() + 1)) {
            result.add(unit);
        }
    }
}
```

Итоговая сложность: O(RC): R количество рядов, C среднее количество юнитов в ряду.

### Задача 4: UnitTargetPathFinderImpl.getTargetPath

Поле фиксированного размера: WIDTH = 27, HEIGHT = 21 и учтены восемь возможных направлений движения (включая диагонали) 
через массивы DX и DY.

Решил использовать A* для решеия данной задачки. Первым этапом является создание карты блокировок:
dсе клетки, занятые юнитами (кроме цели), помечаются как блокированные, что предотвращает проход через другие юниты.
```java
boolean[][] blocked = new boolean[WIDTH][HEIGHT];

for (Unit unit : existingUnitList) {
    if (!unit.equals(targetUnit)) {
        blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
    }
}
```

Инициализируем A*:
```java
PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
boolean[][] closed = new boolean[WIDTH][HEIGHT];
int[][] gScore = new int[WIDTH][HEIGHT];
Edge[][] parent = new Edge[WIDTH][HEIGHT];
```

Инициализируем стартовую позицию:
```java
gScore[startX][startY] = 0;
int hStart = heuristic(startX, startY, targetX, targetY);
openSet.add(new Node(startX, startY, 0, hStart));
```

Для эвристики используем расстояние Чебышева -- метрику на векторном пространстве, 
которая задаётся как максимальная абсолютная разница между соответствующими координатами двух точек.

```java
private int heuristic(int x, int y, int tx, int ty) {
    return Math.max(Math.abs(x - tx), Math.abs(y - ty));
}
```

Основной цикл A*.
1) Выбирается клетка с минимальным f.
2) Проверяется достижение цели.
3) Рассматриваются все соседние клетки (8 направлений).
4) Если клетка не блокирована и не посещена то обновляется gScore и добавляется в openSet.
```java
while (!openSet.isEmpty()) {
    Node current = openSet.poll();

    if (current.x == targetX && current.y == targetY) {
        return buildPath(parent, current.x, current.y);
    }

    if (closed[current.x][current.y]) continue;
    closed[current.x][current.y] = true;

    for (int i = 0; i < 8; i++) {
        int nx = current.x + DX[i];
        int ny = current.y + DY[i];
        ...
        openSet.add(new Node(nx, ny, tentativeG, f));
    }
}
```

После решения восстанавливаем путь.
1) От цели идём по родительским клеткам до старта.
2) Получаем путь от старта к цели.
```java
private List<Edge> buildPath(Edge[][] parent, int x, int y) {
    List<Edge> path = new ArrayList<>();
    Edge current = new Edge(x, y);

    while (current != null) {
        path.add(current);
        current = parent[current.getX()][current.getY()];
    }

    Collections.reverse(path);
    return path;
}
```

Итоговая временная сложность c использованием PriorityQueue при добавлении и удалении: O(logn).
В худшем случае каждая клетка может быть посещена один раз и добавлена в очередь => O(nlogn).
Проверка соседей это O(1) на соседство => умножение на 8 не влияет на порядок => остаётся O(N log N).
При восстановлении пути длина пути ≤ N => O(N).

Итоговой сложнстью является O(nlogn).

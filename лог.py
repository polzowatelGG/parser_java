from datetime import *

logs = open('/Users/gleb-djan/Desktop/logs.txt' )
finish_line=[]
def search_DCOT():
    for line in logs:
        if 'Data collected on-time' in line:
            finish_line.append(line)
        if len(finish_line)==18:
            return finish_line
finish_line = search_DCOT()

uuid=[]
for line in finish_line:
    uuid.append(line[101:139])

finish_time=[]
for line in finish_line:
    finish_time.append(line[:23])

logs.close
logs = open('/Users/gleb-djan/Desktop/logs.txt' )

start_time=[]
def search_dCCD():
    for line in logs:
        for x in uuid:
            if x in line and ": 'dataCollectorCountDownLatch'" in line:
                start_time.append(line[:23])
                if len(start_time)==18:
                    return start_time
start_time=search_dCCD()

print('\n', 'uuid: ', uuid,'\n','\n')
print('start time: ',start_time,'\n','\n','finish time: ', finish_time, '\n','\n')
 
# Преобразуем строки в объекты datetime
start_time = [datetime.strptime(st, '%Y-%m-%d %H:%M:%S.%f') for st in start_time]
finish_time = [datetime.strptime(ft, '%Y-%m-%d %H:%M:%S.%f') for ft in finish_time]

# Вычисляем разницу
time_differences = [ft - st for st, ft in zip(start_time, finish_time)]

time_seconds = []
for diff in time_differences:
    time_seconds.append(diff.total_seconds())

Ans = (sum(time_seconds)) / len(time_seconds)

print('difference time: ',time_seconds,'\n','\n',Ans)
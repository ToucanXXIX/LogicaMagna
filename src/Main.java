void main() {
    LogicaMagna game = new LogicaMagna();
    var dirList = new DataManager(new File("./data")).getLevelList();
    for(var file : dirList) {
        System.out.println(file.toString());
    }
}

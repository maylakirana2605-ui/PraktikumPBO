package id.ac.polinema.polimorfisme.zombie;

public class MainTugas2 {
    public static void main(String[] args) {
        Destroyable[] targets = {
            new WalkingZombie(100, 1),
            new JumpingZombie(100, 2),
            new Barrier(100)
        };
        Plant p = new Plant();

        for (int i = 0; i < 4; i++) {
            for (Destroyable d : targets) {
                p.doDestroy(d);
            }
        }

        for (Destroyable d : targets) {
            if (d instanceof Zombie) {
                Zombie z = (Zombie) d;
                z.heal();
                System.out.println(z.getZombieInfo());
            } else if (d instanceof Barrier) {
                Barrier b = (Barrier) d;
                System.out.println(b.getBarrierInfo());
            }
        }
    }
}
